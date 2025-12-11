#!/usr/bin/env groovy

def call(Map config = [:]) {
    def containerName = config.containerName ?: 'my-container'
    def appPort = config.appPort ?: '8080'
    
    echo "════════════════════════════════════"
    echo "❌ Pipeline Failed! Initiating Rollback..."
    echo "════════════════════════════════════"
    
    if (env.PREVIOUS_IMAGE && env.PREVIOUS_IMAGE != "") {
        try {
            echo "Rolling back to: ${env.PREVIOUS_IMAGE}"
            
            sh "docker rm -f ${containerName} || true"
            
            sh """
                docker run -d -p ${appPort}:8080 \
                --name ${containerName} \
                --restart unless-stopped \
                ${env.PREVIOUS_IMAGE}
            """
            
            sleep(time: 10, unit: 'SECONDS')
            
            echo "✅ Rollback Successful!"
            
        } catch (Exception e) {
            echo "❌ Rollback Failed: ${e.message}"
        }
    } else {
        echo "⚠️ No previous version to rollback to"
    }
}
