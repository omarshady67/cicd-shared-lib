#!/usr/bin/env groovy

/**
 * Rollback to previous version on failure
 *
 * @param containerName - Container name
 * @param appPort - Application port
 */
def call(Map config = [:]) {
    def containerName = config.containerName ?: 'my-container'
    def appPort = config.appPort ?: '8080'

    node { // <--- هنا
        echo "════════════════════════════════════"
        echo "❌ Pipeline Failed! Initiating Rollback..."
        echo "════════════════════════════════════"

        if (env.PREVIOUS_IMAGE && env.PREVIOUS_IMAGE != "") {
            try {
                echo "Rolling back to: ${env.PREVIOUS_IMAGE}"

                // إيقاف الـ container الفاشل
                sh "docker rm -f ${containerName} || true"

                // تشغيل النسخة السابقة
                sh """
                    docker run -d -p ${appPort}:8080 \
                    --name ${containerName} \
                    --restart unless-stopped \
                    ${env.PREVIOUS_IMAGE}
                """

                sleep(time: 10, unit: 'SECONDS')

                // التحقق من نجاح الـ rollback
                def rollbackStatus = sh(
                    script: "docker ps --filter name=${containerName} --format '{{.Status}}'",
                    returnStdout: true
                ).trim()

                if (rollbackStatus.contains("Up")) {
                    echo "════════════════════════════════════"
                    echo "✅ Rollback Successful!"
                    echo "Application restored to: ${env.PREVIOUS_IMAGE}"
                    echo "════════════════════════════════════"
                } else {
                    echo "❌ Rollback container failed to start"
                }

            } catch (Exception e) {
                echo "════════════════════════════════════"
                echo "❌ Rollback Failed: ${e.message}"
                echo "⚠️ Manual intervention required!"
                echo "Try: docker run -d -p ${appPort}:8080 --name ${containerName} ${env.PREVIOUS_IMAGE}"
                echo "════════════════════════════════════"
            }
        } else {
            echo "════════════════════════════════════"
            echo "⚠️ No previous version to rollback to"
            echo "This might be the first deployment"
            echo "════════════════════════════════════"
        }
    } // نهاية node
}
