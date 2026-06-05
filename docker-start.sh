#!/bin/bash
# ============================================
# 智慧社区平台 - Docker 启动脚本
# ============================================
# 此脚本用于在 Docker 服务器 (10.107.248.40) 上
# 启动 MySQL 和 Redis 服务
# ============================================

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 打印带颜色的消息
print_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查 Docker 是否安装
check_docker() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker 未安装，请先安装 Docker"
        exit 1
    fi

    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose 未安装，请先安装 Docker Compose"
        exit 1
    fi

    print_info "Docker 环境检查通过"
}

# 启动服务
start_services() {
    print_info "启动 MySQL 和 Redis 服务..."

    # 构建并启动所有服务
    docker-compose up -d

    if [ $? -eq 0 ]; then
        print_info "服务启动成功！"
        print_info "等待服务初始化..."
        sleep 10
        show_status
    else
        print_error "服务启动失败"
        exit 1
    fi
}

# 停止服务
stop_services() {
    print_info "停止 MySQL 和 Redis 服务..."
    docker-compose down
    print_info "服务已停止"
}

# 重启服务
restart_services() {
    print_info "重启 MySQL 和 Redis 服务..."
    docker-compose restart
    print_info "服务已重启"
}

# 查看状态
show_status() {
    echo ""
    print_info "服务状态："
    docker-compose ps
    echo ""
    print_info "连接信息："
    echo "  - MySQL: 10.107.248.40:3306"
    echo "    - 数据库: smart_community"
    echo "    - 用户名: community"
    echo "    - 密码: community123456"
    echo "    - Root密码: root123456"
    echo ""
    echo "  - Redis: 10.107.248.40:6379"
    echo ""
    print_info "本地应用配置："
    echo "  - 在本地 IDE 中运行 SmartCommunityApplication.java"
    echo "  - 访问接口文档: http://localhost:8080/doc.html"
}

# 查看日志
show_logs() {
    if [ -z "$1" ]; then
        docker-compose logs -f
    else
        docker-compose logs -f $1
    fi
}

# 清理数据
clean_data() {
    print_warn "即将删除所有数据（包括数据库数据）！"
    read -p "确认删除？(y/n): " confirm
    if [ "$confirm" = "y" ]; then
        docker-compose down -v
        print_info "数据已清理"
    else
        print_info "取消操作"
    fi
}

# 显示帮助
show_help() {
    echo "智慧社区平台 Docker 管理脚本"
    echo ""
    echo "使用方式: ./docker-start.sh [命令]"
    echo ""
    echo "命令:"
    echo "  start     启动 MySQL 和 Redis 服务"
    echo "  stop      停止所有服务"
    echo "  restart   重启所有服务"
    echo "  status    查看服务状态"
    echo "  logs      查看日志（可指定服务名，如: logs mysql）"
    echo "  clean     清理所有数据"
    echo "  help      显示帮助信息"
    echo ""
    echo "部署说明："
    echo "  1. 将此脚本和 docker-compose.yml、sql 目录上传到 Docker 服务器 (10.107.248.40)"
    echo "  2. 在 Docker 服务器上执行: ./docker-start.sh start"
    echo "  3. 在本地 IDE 中运行 SmartCommunityApplication.java"
}

# 主函数
main() {
    check_docker

    case "$1" in
        start)
            start_services
            ;;
        stop)
            stop_services
            ;;
        restart)
            restart_services
            ;;
        status)
            show_status
            ;;
        logs)
            show_logs $2
            ;;
        clean)
            clean_data
            ;;
        help|*)
            show_help
            ;;
    esac
}

main "$@"
