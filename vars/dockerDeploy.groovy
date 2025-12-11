#!/usr/bin/env groovy

/**
 * Deploy Docker Container with health check
 *
 * @param imageName - Docker image name
 * @param imageTag - Image tag to deploy
 * @param containerName - Container name
 * @param appPort - External port mapping
 * @param healthCheckWait - Wait time for health check (seconds)
 */
def call(Map config = [:]) {
    def imageName = config.imageName ?: 'my-app'
    def imageTag = config.imageTag ?: 'latest'
    def containerName = config.containerName ?: 'my-container'
    def appPort = config.appPort ?: '8080'
    def healthCheckWait = config.healthCheckWait ?: 15

    node { // <--- هنا
        echo "════════════════════════════════════"
        echo "Deploying Container..."
        echo "Image: ${imageName}:${imageTag}"
        echo "Container: ${containerName}"
        echo "Port: ${appPort}:8080"
        echo "════════════════════════════════════"

        // حفظ الـ image السابق للـ rollback
        try {
            env.PREVIOUS_IMAGE = sh(
                script: "docker ps --filter name=${containerName} --format '{{.Image}}'",
                returnStdout: true
            ).trim()
            echo "Previous image saved: ${env.PREVIOUS_IMAGE}"
        } catch (Exception e) {
            echo "No previous container found"
            env.PREVIOUS_IMAGE = ""
        }

        // إيقاف الـ container القديم
        sh "docker rm -f ${containerName} || true"

        sh """
            docker run -d -p ${appPort}:8080 \
            --name ${containerName} \
            --restart unless-stopped \
            ${imageName}:${imageTag}
        """

        echo "Waiting ${healthCheckWait} seconds for startup..."
        sleep(time: healthCheckWait, unit: 'SECONDS')

        // Health check
        def containerRunning = sh(
            script: "docker ps --filter name=${containerName} --format '{{.Status}}'",
            returnStdout: true
        ).trim()

        if (containerRunning.contains("Up")) {
            echo "✅ Container is running successfully!"

            def httpStatus = sh(
                script: "curl -s -o /dev/null -w '%{http_code}' http://localhost:${appPort} || echo 'failed'",
                returnStdout: true
            ).trim()

            if (httpStatus == "200" || httpStatus == "302" || httpStatus == "404") {
                echo "✅ Application is responding (HTTP ${httpStatus})"
            } else {
                echo "⚠️ Application may not be fully ready (got: ${httpStatus})"
            }
        } else {
            error("❌ Container failed to start!")
        }

        echo "════════════════════════════════════"
        echo "Deployment Completed!"
        echo "Access: http://localhost:${appPort}"
        echo "════════════════════════════════════"
    } // نهاية node
}
