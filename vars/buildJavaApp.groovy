#!/usr/bin/env groovy

def call(Map config = [:]) {
    def workDir = config.workDir ?: '/var/lib/jenkins/workspace/cicd-lab2'
    def skipTests = config.skipTests ?: true
    
    echo "════════════════════════════════════"
    echo "Building Java Application..."
    echo "Working Directory: ${workDir}"
    echo "Skip Tests: ${skipTests}"
    echo "════════════════════════════════════"
    
    dir(workDir) {
        if (skipTests) {
            sh 'mvn clean package -DskipTests'
        } else {
            sh 'mvn clean package'
        }
    }
    
    echo "✅ Java Build Completed!"
}
