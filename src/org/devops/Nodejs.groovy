/**
@Library('jenkinslibrary@main') _
def nodejs = nodejsHelper(this)

pipeline {
    agent any
    
    parameters {
    choice choices: ['dev', 'prod'], description: '打包环境', name: 'NPM_BUILD_ENV'
    }
    
    stages {
        stage ('Example') {
            steps {
                script {
                    nodejs.install("npm").build()
                }
            }
        }
    }
}
**/

package org.devops

class Nodejs implements Serializable {
    def script
    String pkgManager = "npm"

    Nodejs(script) {
        this.script = script
    }

    def install(pkgManager = "npm", installCmd = "ci") {
        this.pkgManager = pkgManager

        // 打印 Node.js 版本
        script.echo "Node.js version:"
        script.sh "node -v"

        script.echo "Package manager: ${pkgManager}"
        script.sh "${pkgManager} --version"

        String installCommand = "${pkgManager} ${installCmd}"
        script.echo "Executing: ${installCommand}"

        def exitCode = script.sh(script: installCommand, returnStatus: true)
        if (exitCode != 0) {
            script.error "${installCommand} failed with exit code: ${exitCode}"
        }

        return this
    }

    def build() {
        def buildEnv = script.params?.NPM_BUILD_ENV

        if (buildEnv) {
            script.echo "NPM_BUILD_ENV detected: ${buildEnv}"
        } else {
            script.echo "No NPM_BUILD_ENV provided, using default build"
        }

        String buildCommand = buildEnv
            ? "${pkgManager} run build:${buildEnv}"
            : "${pkgManager} run build"

        script.echo "Executing: ${buildCommand}"

        def exitCode = script.sh(script: buildCommand, returnStatus: true)
        if (exitCode != 0) {
            script.error "${buildCommand} failed with exit code: ${exitCode}"
        }

        return this
    }
}
