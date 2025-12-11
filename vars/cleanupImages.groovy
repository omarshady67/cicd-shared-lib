#!/usr/bin/env groovy

def call(Map config = [:]) {
    def imageName = config.imageName ?: 'my-app'
    def keepVersions = config.keepVersions ?: 5
    
    echo "════════════════════════════════════"
    echo "Cleaning up old images..."
    echo "════════════════════════════════════"
    
    sh """
        docker images ${imageName} --format '{{.Tag}}' | \
        grep -v 'latest' | \
        tail -n +${keepVersions + 1} | \
        xargs -r -I {} docker rmi ${imageName}:{} || true
    """
    
    sh "docker image prune -f || true"
    
    echo "✅ Cleanup completed!"
}
