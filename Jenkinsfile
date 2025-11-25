pipeline {
    agent any
    environment {
        BUILD_OUTPUT = "/home/ubuntu/xiaoyoulu/backend"
        ROOT_DIR = "${WORKSPACE}"
        GATEWAY_PORT = "9000"
        AUTH_PORT = "9001"
        COMMUNITY_PORT = "9002"
        AGENT_PORT = "9003"
        MANAGER_PORT = "9004"
        LOG_DIR = "/home/ubuntu/xiaoyoulu/backend/logs"
    }

    stages {
        stage('拉取代码') {
            steps {
                checkout scmGit(branches: [[name: '*/master']], extensions: [], userRemoteConfigs: [[credentialsId: 'f7b5401b-ad81-4e97-a126-f652cdc58706', url: 'https://cnb.cool/szu/SFriendSZ/Platform']])
            }
        }

        stage('初始化根项目') {
            steps {
                dir("${ROOT_DIR}") {
                    sh 'mvn clean install -N -Dmaven.test.skip=true'
                }
            }
        }

        stage('构建基础框架层') {
            steps {
                dir("${ROOT_DIR}/framework") {
                    sh 'mvn clean install -Dmaven.test.skip=true'
                }
            }
        }

        stage('构建公共组件层') {
            steps {
                dir("${ROOT_DIR}/components") {
                    sh 'mvn clean install -Dmaven.test.skip=true'
                }
            }
        }

        // 新增：先停止所有旧进程（确保文件不被占用）
        stage('停止旧进程') {
            steps {
                script {
                    echo "停止所有旧服务进程..."
                    // 停止各服务进程（-r参数：没有进程时不报错）
                    sh """
                        lsof -i:${GATEWAY_PORT} -t | xargs -r kill -9
                        lsof -i:${AUTH_PORT} -t | xargs -r kill -9
                        lsof -i:${COMMUNITY_PORT} -t | xargs -r kill -9
                        lsof -i:${AGENT_PORT} -t | xargs -r kill -9
                        lsof -i:${MANAGER_PORT} -t | xargs -r kill -9

                        # 等待进程彻底终止（可选，视系统情况调整）
                        sleep 3
                    """
                }
            }
        }

        // 清理旧产物（此时进程已停止，无文件占用）
        stage('清理旧构建产物') {
            steps {
                script {
                    echo "清理旧的构建产物..."
                    sh """
                        rm -f ${BUILD_OUTPUT}/application-gateway/*.jar
                        rm -f ${BUILD_OUTPUT}/application-auth/*.jar
                        rm -f ${BUILD_OUTPUT}/application-community/*.jar
                        rm -f ${BUILD_OUTPUT}/application-agent/*.jar
                        rm -f ${BUILD_OUTPUT}/application-manager/*.jar
                        find ${LOG_DIR} -name "*.log" -type f -mtime +3 -delete
                    """
                }
            }
        }

        stage('构建应用服务层') {
            parallel {
                stage('构建网关服务') {
                    steps {
                        dir("${ROOT_DIR}/application/application-gateway") {
                            sh 'mvn clean package -Dmaven.test.skip=true'
                        }
                        sh 'mkdir -p ${BUILD_OUTPUT}/application-gateway && cp ${ROOT_DIR}/application/application-gateway/target/*.jar ${BUILD_OUTPUT}/application-gateway/'
                    }
                }

                stage('构建认证服务') {
                    steps {
                        dir("${ROOT_DIR}/application/application-auth") {
                            sh 'mvn clean package -Dmaven.test.skip=true'
                        }
                        sh 'mkdir -p ${BUILD_OUTPUT}/application-auth && cp ${ROOT_DIR}/application/application-auth/target/*.jar ${BUILD_OUTPUT}/application-auth/'
                    }
                }

                stage('构建社区服务') {
                    steps {
                        dir("${ROOT_DIR}/application/application-community") {
                            sh 'mvn clean package -Dmaven.test.skip=true'
                        }
                        sh 'mkdir -p ${BUILD_OUTPUT}/application-community && cp ${ROOT_DIR}/application/application-community/target/*.jar ${BUILD_OUTPUT}/application-community/'
                    }
                }

                stage('构建AI服务') {
                    steps {
                        dir("${ROOT_DIR}/application/application-agent") {
                            sh 'mvn clean package -Dmaven.test.skip=true'
                        }
                        sh 'mkdir -p ${BUILD_OUTPUT}/application-agent && cp ${ROOT_DIR}/application/application-agent/target/*.jar ${BUILD_OUTPUT}/application-agent/'
                    }
                }

                stage('构建管理服务') {
                    steps {
                         dir("${ROOT_DIR}/application/application-manager") {
                             sh 'mvn clean package -Dmaven.test.skip=true'
                         }
                         sh 'mkdir -p ${BUILD_OUTPUT}/application-manager && cp ${ROOT_DIR}/application/application-manager/target/*.jar ${BUILD_OUTPUT}/application-manager/'
                    }

                }
            }
        }

        stage('部署服务') {
            steps {
                sh '/home/ubuntu/xiaoyoulu/backend/restart.sh'
            }
        }
    }

    post {
        success {
            echo "所有模块构建完成，产物已输出至 ${BUILD_OUTPUT}"
            echo "服务已部署启动，日志路径：${LOG_DIR}"
        }
        failure {
            echo "构建失败，请检查日志"
        }
    }
}