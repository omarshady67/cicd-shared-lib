#!/usr/bin/env groovy

/**
 * Build Docker Image with versioning
 *
 * @param imageName - Docker image name
 * @param imageTag - Image tag/version
 * @param workDir - Dockerfile location
 */
def call(Map config = [:]) {
    def imageName = config.imageName ?: 'my-app'
    def imageTag = config.imageTag ?: 'latest'
    def workDir = config.workDir ?: '.'

    node { // <--- هنا
        echo "════════════════════════════════════"
        echo "Building Docker Image..."
        echo "Image: ${imageName}:${imageTag}"
        echo "Working Directory: ${workDir}"
        echo "════════════════════════════════════"

        dir(workDir) {
            sh """
                docker build -t ${imageName}:${imageTag} .
                docker tag ${imageName}:${imageTag} ${imageName}:latest
            """
        }

        echo "✅ Docker Image Built: ${imageName}:${imageTag}"
    } // نهاية node
}
