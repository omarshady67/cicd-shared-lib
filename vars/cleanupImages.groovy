#!/usr/bin/env groovy

/**
 * Cleanup old Docker images
 *
 * @param imageName - Image name to cleanup
 * @param keepVersions - Number of versions to keep (default: 5)
 */
def call(Map config = [:]) {
    def imageName = config.imageName ?: 'my-app'
    def keepVersions = config.keepVersions ?: 5

    node { // <--- هنا
        echo "════════════════════════════════════"
        echo "Cleaning up old images..."
        echo "Image: ${imageName}"
        echo "Keeping last ${keepVersions} versions"
        echo "════════════════════════════════════"

        // حذف الـ versions القديمة
        sh """
            docker images ${imageName} --format '{{.Tag}}' | \
            grep -v 'latest' | \
            tail -n +${keepVersions + 1} | \
            xargs -r -I {} docker rmi ${imageName}:{} || true
        """

        // حذف dangling images
        sh "docker image prune -f || true"

        echo "✅ Cleanup completed!"

        // عرض الـ images المتبقية
        sh "docker images ${imageName}"
    } // نهاية node
}
