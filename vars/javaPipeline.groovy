def call() {
    buildJavaApp()
    cleanupImages()
    dockerBuild()
    dockerDeploy()
    rollbackOnFailure()
}
