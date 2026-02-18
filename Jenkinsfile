/* import shared library */
@Library('jenkins-shared-library')_

pipeline {
  environment {
      registry = "brainwaves/bw-reader"
      registryCredential = 'dockerhub'
      dockerImage = ''
      JAVA_HOME="${tool 'Java8'}"
      PATH="${env.JAVA_HOME}/bin:${env.PATH}"
      ANDROID_HOME="/usr/lib/android-sdk-linux"
  }
  tools {
      jdk "Java8"
  }
  agent any
  stages {

    stage('Cloning Git') {
      steps {
        checkout scm
      }
    }

    stage('build_Project'){
       steps{
            sh './gradlew clean build'
       }
    }

    stage('publish_APK'){
           steps{
                sh './gradlew uploadFileToSlack'
           }
    }

  }
  post {
        always {
           slackNotificator(currentBuild.currentResult)
        }
    }
}
