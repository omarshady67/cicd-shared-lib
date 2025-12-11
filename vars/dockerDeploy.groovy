#!/usr/bin/env groovy

def call(Map config = [:]) {
    def imageName = config.imageName ?: 'my-app'
    def imageTag = config.imageTag ?: 'latest'
    def containerName = config.containerName ?: 'my-container'
    def appPort = config.appPort ?: '8080'
    def healthCheckWait = config.healthCheckWait ?: 15
    
    echo "════════════════════════════════════"
    echo "Deploying Container..."
    echo "════════════════════════════════════"
    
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
    
    sh "docker rm -f ${containerName} || true"
    
    sh """
        docker run -d -p ${appPort}:8080 \
        --name ${containerName} \
        --restart unless-stopped \
        ${imageName}:${imageTag}
    """
    
    echo "Waiting ${healthCheckWait} seconds..."
    sleep(time: healthCheckWait, unit: 'SECONDS')
    
    def containerRunning = sh(
        script: "docker ps --filter name=${containerName} --format '{{.Status}}'",
        returnStdout: true
    ).trim()
    
    if (containerRunning.contains("Up")) {
        echo "✅ Container is running!"
    } else {
        error("❌ Container failed to start!")
    }
}
