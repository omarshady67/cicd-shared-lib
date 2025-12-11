#!/usr/bin/env groovy

def call(Map config = [:]) {
    def imageName = config.imageName ?: 'my-app'
    def imageTag = config.imageTag ?: 'latest'
    def workDir = config.workDir ?: '.'
    
    echo "════════════════════════════════════"
    echo "Building Docker Image..."
    echo "Image: ${imageName}:${imageTag}"
    echo "════════════════════════════════════"
    
    dir(workDir) {
        sh """
            docker build -t ${imageName}:${imageTag} .
            docker tag ${imageName}:${imageTag} ${imageName}:latest
        """
    }
    
    echo "✅ Docker Image Built: ${imageName}:${imageTag}"
}
