#!/bin/bash

# Sistema de Controle de Acesso - Script de Inicialização
# Este script facilita o setup e execução do sistema

set -e

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Função para imprimir mensagens coloridas
print_message() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_header() {
    echo -e "${BLUE}================================${NC}"
    echo -e "${BLUE}  Sistema de Controle de Acesso${NC}"
    echo -e "${BLUE}================================${NC}"
}

# Verificar se Docker está instalado
check_docker() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker não está instalado. Por favor, instale o Docker primeiro."
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose não está instalado. Por favor, instale o Docker Compose primeiro."
        exit 1
    fi
    
    print_message "Docker e Docker Compose encontrados ✓"
}

# Verificar se Java está instalado (para desenvolvimento)
check_java() {
    if command -v java &> /dev/null; then
        JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
        if [ "$JAVA_VERSION" -ge 17 ]; then
            print_message "Java $JAVA_VERSION encontrado ✓"
        else
            print_warning "Java 17+ é recomendado. Versão atual: $JAVA_VERSION"
        fi
    else
        print_warning "Java não encontrado. Necessário apenas para desenvolvimento local."
    fi
}

# Verificar se Maven está instalado (para desenvolvimento)
check_maven() {
    if command -v mvn &> /dev/null; then
        print_message "Maven encontrado ✓"
    else
        print_warning "Maven não encontrado. Necessário apenas para desenvolvimento local."
    fi
}

# Construir a aplicação
build_app() {
    print_message "Construindo aplicação..."
    
    if command -v mvn &> /dev/null; then
        mvn clean package -DskipTests
        print_message "Aplicação construída com sucesso ✓"
    else
        print_warning "Maven não encontrado. Usando imagem Docker para build."
    fi
}

# Iniciar serviços com Docker Compose
start_services() {
    print_message "Iniciando serviços com Docker Compose..."
    
    # Parar serviços existentes
    docker-compose -f docker/docker-compose.yml down 2>/dev/null || true
    
    # Iniciar serviços
    docker-compose -f docker/docker-compose.yml up -d
    
    print_message "Aguardando serviços ficarem prontos..."
    sleep 30
    
    # Verificar status dos serviços
    print_message "Verificando status dos serviços..."
    docker-compose -f docker/docker-compose.yml ps
}

# Verificar saúde dos serviços
check_health() {
    print_message "Verificando saúde dos serviços..."
    
    # Aguardar PostgreSQL
    print_message "Aguardando PostgreSQL..."
    until docker-compose -f docker/docker-compose.yml exec -T postgres pg_isready -U controle_acesso -d controle_acesso; do
        sleep 2
    done
    print_message "PostgreSQL pronto ✓"
    
    # Aguardar Redis
    print_message "Aguardando Redis..."
    until docker-compose -f docker/docker-compose.yml exec -T redis redis-cli ping; do
        sleep 2
    done
    print_message "Redis pronto ✓"
    
    # Aguardar aplicação
    print_message "Aguardando aplicação..."
    until curl -f http://localhost:8080/api/v1/actuator/health 2>/dev/null; do
        sleep 5
    done
    print_message "Aplicação pronta ✓"
}

# Mostrar informações de acesso
show_access_info() {
    echo ""
    print_message "🎉 Sistema iniciado com sucesso!"
    echo ""
    echo -e "${BLUE}📱 Acesso ao Sistema:${NC}"
    echo "   Frontend: http://localhost"
    echo "   API: http://localhost:8080/api/v1"
    echo "   Swagger: http://localhost:8080/swagger-ui.html"
    echo "   Health: http://localhost:8080/api/v1/actuator/health"
    echo ""
    echo -e "${BLUE}🔐 Credenciais Padrão:${NC}"
    echo "   Usuário: admin"
    echo "   Senha: admin123"
    echo ""
    echo -e "${BLUE}📊 Serviços:${NC}"
    echo "   PostgreSQL: localhost:5432"
    echo "   Redis: localhost:6379"
    echo "   MinIO: http://localhost:9000 (minioadmin/minioadmin)"
    echo "   Kafka: localhost:9092"
    echo ""
    echo -e "${BLUE}📝 Comandos Úteis:${NC}"
    echo "   Ver logs: docker-compose -f docker/docker-compose.yml logs -f"
    echo "   Parar: docker-compose -f docker/docker-compose.yml down"
    echo "   Reiniciar: docker-compose -f docker/docker-compose.yml restart"
    echo ""
}

# Parar serviços
stop_services() {
    print_message "Parando serviços..."
    docker-compose -f docker/docker-compose.yml down
    print_message "Serviços parados ✓"
}

# Limpar dados
clean_data() {
    print_warning "Isso irá remover todos os dados. Tem certeza? (y/N)"
    read -r response
    if [[ "$response" =~ ^[Yy]$ ]]; then
        print_message "Removendo volumes e dados..."
        docker-compose -f docker/docker-compose.yml down -v
        docker system prune -f
        print_message "Dados removidos ✓"
    else
        print_message "Operação cancelada"
    fi
}

# Mostrar logs
show_logs() {
    print_message "Mostrando logs dos serviços..."
    docker-compose -f docker/docker-compose.yml logs -f
}

# Menu principal
show_menu() {
    echo ""
    echo -e "${BLUE}Escolha uma opção:${NC}"
    echo "1) Iniciar sistema completo"
    echo "2) Parar sistema"
    echo "3) Reiniciar sistema"
    echo "4) Mostrar logs"
    echo "5) Verificar status"
    echo "6) Limpar dados"
    echo "7) Sair"
    echo ""
    read -p "Digite sua opção (1-7): " option
    
    case $option in
        1)
            start_complete
            ;;
        2)
            stop_services
            ;;
        3)
            stop_services
            sleep 5
            start_complete
            ;;
        4)
            show_logs
            ;;
        5)
            docker-compose -f docker/docker-compose.yml ps
            ;;
        6)
            clean_data
            ;;
        7)
            print_message "Saindo..."
            exit 0
            ;;
        *)
            print_error "Opção inválida"
            show_menu
            ;;
    esac
}

# Iniciar sistema completo
start_complete() {
    print_header
    check_docker
    check_java
    check_maven
    build_app
    start_services
    check_health
    show_access_info
}

# Função principal
main() {
    if [ $# -eq 0 ]; then
        show_menu
    else
        case $1 in
            start)
                start_complete
                ;;
            stop)
                stop_services
                ;;
            restart)
                stop_services
                sleep 5
                start_complete
                ;;
            logs)
                show_logs
                ;;
            status)
                docker-compose -f docker/docker-compose.yml ps
                ;;
            clean)
                clean_data
                ;;
            *)
                echo "Uso: $0 [start|stop|restart|logs|status|clean]"
                echo "Ou execute sem argumentos para ver o menu interativo"
                exit 1
                ;;
        esac
    fi
}

# Executar função principal
main "$@"