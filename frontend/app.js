// Sistema de Controle de Acesso - Frontend JavaScript

class ControleAcessoApp {
    constructor() {
        this.apiBaseUrl = 'http://localhost:8080/api/v1';
        this.currentUser = null;
        this.cameraStream = null;
        this.init();
    }

    init() {
        this.setupEventListeners();
        this.loadDashboard();
        this.checkAuth();
    }

    setupEventListeners() {
        // Sidebar navigation
        document.querySelectorAll('.list-group-item[data-section]').forEach(item => {
            item.addEventListener('click', (e) => {
                e.preventDefault();
                this.showSection(item.dataset.section);
            });
        });

        // Photo input change
        document.getElementById('photo-input').addEventListener('change', (e) => {
            this.handlePhotoUpload(e.target.files[0]);
        });

        // Search functionality
        document.getElementById('search-name').addEventListener('input', (e) => {
            this.debounce(() => this.searchPeople(), 500)();
        });
    }

    // Authentication
    async checkAuth() {
        const token = localStorage.getItem('accessToken');
        if (!token) {
            this.showLoginModal();
            return;
        }

        try {
            const response = await fetch(`${this.apiBaseUrl}/auth/me`, {
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });

            if (!response.ok) {
                throw new Error('Token inválido');
            }

            this.currentUser = await response.json();
        } catch (error) {
            console.error('Erro de autenticação:', error);
            this.showLoginModal();
        }
    }

    showLoginModal() {
        // Implementar modal de login
        console.log('Mostrar modal de login');
    }

    async login(username, password) {
        try {
            const response = await fetch(`${this.apiBaseUrl}/auth/login`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ username, password })
            });

            if (!response.ok) {
                throw new Error('Credenciais inválidas');
            }

            const data = await response.json();
            localStorage.setItem('accessToken', data.accessToken);
            localStorage.setItem('refreshToken', data.refreshToken);
            this.currentUser = data;
            
            return true;
        } catch (error) {
            console.error('Erro no login:', error);
            return false;
        }
    }

    logout() {
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        this.currentUser = null;
        this.showLoginModal();
    }

    // Navigation
    showSection(sectionName) {
        // Hide all sections
        document.querySelectorAll('.content-section').forEach(section => {
            section.style.display = 'none';
        });

        // Remove active class from sidebar items
        document.querySelectorAll('.list-group-item').forEach(item => {
            item.classList.remove('active');
        });

        // Show selected section
        const section = document.getElementById(`${sectionName}-section`);
        if (section) {
            section.style.display = 'block';
            section.classList.add('fade-in');
        }

        // Add active class to clicked item
        const activeItem = document.querySelector(`[data-section="${sectionName}"]`);
        if (activeItem) {
            activeItem.classList.add('active');
        }

        // Load section data
        this.loadSectionData(sectionName);
    }

    async loadSectionData(sectionName) {
        switch (sectionName) {
            case 'dashboard':
                await this.loadDashboard();
                break;
            case 'pessoas':
                await this.loadPeople();
                break;
            case 'equipamentos':
                await this.loadEquipments();
                break;
            case 'eventos':
                await this.loadEvents();
                break;
        }
    }

    // Dashboard
    async loadDashboard() {
        try {
            // Load stats
            const [pessoas, equipamentos, eventos] = await Promise.all([
                this.fetchWithAuth('/pessoas?size=1'),
                this.fetchWithAuth('/equipamentos?size=1'),
                this.fetchWithAuth('/eventos?size=1')
            ]);

            document.getElementById('total-pessoas').textContent = pessoas.totalElements || 0;
            document.getElementById('equipamentos-online').textContent = equipamentos.content?.filter(e => e.online).length || 0;
            document.getElementById('eventos-hoje').textContent = eventos.totalElements || 0;

            // Calculate success rate
            const todayEvents = eventos.content || [];
            const successEvents = todayEvents.filter(e => e.sucesso).length;
            const successRate = todayEvents.length > 0 ? Math.round((successEvents / todayEvents.length) * 100) : 0;
            document.getElementById('acessos-sucesso').textContent = `${successRate}%`;

            // Load recent events
            await this.loadRecentEvents();
        } catch (error) {
            console.error('Erro ao carregar dashboard:', error);
        }
    }

    async loadRecentEvents() {
        try {
            const response = await this.fetchWithAuth('/eventos?size=10&sort=dataEvento,desc');
            const events = response.content || [];
            
            const tbody = document.getElementById('recent-events');
            tbody.innerHTML = '';

            events.forEach(event => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${this.formatDateTime(event.dataEvento)}</td>
                    <td>${event.pessoa?.nome || 'N/A'}</td>
                    <td>${event.equipamento?.nome || 'N/A'}</td>
                    <td>${event.tipoEvento}</td>
                    <td>
                        <span class="badge ${event.sucesso ? 'bg-success' : 'bg-danger'}">
                            ${event.sucesso ? 'Sucesso' : 'Falha'}
                        </span>
                    </td>
                `;
                tbody.appendChild(row);
            });
        } catch (error) {
            console.error('Erro ao carregar eventos recentes:', error);
        }
    }

    // People Management
    async loadPeople() {
        try {
            const response = await this.fetchWithAuth('/pessoas?size=50');
            const people = response.content || [];
            
            const tbody = document.getElementById('people-table');
            tbody.innerHTML = '';

            people.forEach(person => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${person.nome}</td>
                    <td>${this.formatCPF(person.cpf)}</td>
                    <td>${person.email || 'N/A'}</td>
                    <td>${person.tipoPessoa}</td>
                    <td>
                        <span class="badge ${person.ativo ? 'bg-success' : 'bg-danger'}">
                            ${person.ativo ? 'Ativo' : 'Inativo'}
                        </span>
                    </td>
                    <td>
                        ${person.templateFacialHash ? 
                            `<span class="quality-score ${this.getQualityClass(person.qualidadeTemplate)}">
                                ${Math.round((person.qualidadeTemplate || 0) * 100)}%
                            </span>` : 
                            '<span class="text-muted">Não cadastrado</span>'
                        }
                    </td>
                    <td>
                        <button class="btn btn-sm btn-outline-primary me-1" onclick="app.editPerson('${person.id}')">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="btn btn-sm btn-outline-danger" onclick="app.deletePerson('${person.id}')">
                            <i class="fas fa-trash"></i>
                        </button>
                    </td>
                `;
                tbody.appendChild(row);
            });
        } catch (error) {
            console.error('Erro ao carregar pessoas:', error);
        }
    }

    async searchPeople() {
        const name = document.getElementById('search-name').value;
        const type = document.getElementById('filter-type').value;
        const status = document.getElementById('filter-status').value;

        let url = '/pessoas?size=50';
        const params = [];
        
        if (name) params.push(`nome=${encodeURIComponent(name)}`);
        if (type) params.push(`tipoPessoa=${type}`);
        if (status) params.push(`ativo=${status}`);
        
        if (params.length > 0) {
            url += '&' + params.join('&');
        }

        try {
            const response = await this.fetchWithAuth(url);
            const people = response.content || [];
            
            const tbody = document.getElementById('people-table');
            tbody.innerHTML = '';

            people.forEach(person => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${person.nome}</td>
                    <td>${this.formatCPF(person.cpf)}</td>
                    <td>${person.email || 'N/A'}</td>
                    <td>${person.tipoPessoa}</td>
                    <td>
                        <span class="badge ${person.ativo ? 'bg-success' : 'bg-danger'}">
                            ${person.ativo ? 'Ativo' : 'Inativo'}
                        </span>
                    </td>
                    <td>
                        ${person.templateFacialHash ? 
                            `<span class="quality-score ${this.getQualityClass(person.qualidadeTemplate)}">
                                ${Math.round((person.qualidadeTemplate || 0) * 100)}%
                            </span>` : 
                            '<span class="text-muted">Não cadastrado</span>'
                        }
                    </td>
                    <td>
                        <button class="btn btn-sm btn-outline-primary me-1" onclick="app.editPerson('${person.id}')">
                            <i class="fas fa-edit"></i>
                        </button>
                        <button class="btn btn-sm btn-outline-danger" onclick="app.deletePerson('${person.id}')">
                            <i class="fas fa-trash"></i>
                        </button>
                    </td>
                `;
                tbody.appendChild(row);
            });
        } catch (error) {
            console.error('Erro ao buscar pessoas:', error);
        }
    }

    // Equipment Management
    async loadEquipments() {
        try {
            const response = await this.fetchWithAuth('/equipamentos');
            const equipments = response.content || [];
            
            const tbody = document.getElementById('equipment-table');
            tbody.innerHTML = '';

            equipments.forEach(equipment => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${equipment.nome}</td>
                    <td>${equipment.ip}:${equipment.porta}</td>
                    <td>${equipment.tipo}</td>
                    <td>
                        <span class="badge ${equipment.online ? 'bg-success' : 'bg-danger'}">
                            ${equipment.online ? 'Online' : 'Offline'}
                        </span>
                    </td>
                    <td>${equipment.ultimaComunicacao ? this.formatDateTime(equipment.ultimaComunicacao) : 'Nunca'}</td>
                    <td>
                        <button class="btn btn-sm btn-outline-primary me-1" onclick="app.testEquipment('${equipment.id}')">
                            <i class="fas fa-wifi"></i>
                        </button>
                        <button class="btn btn-sm btn-outline-secondary" onclick="app.editEquipment('${equipment.id}')">
                            <i class="fas fa-edit"></i>
                        </button>
                    </td>
                `;
                tbody.appendChild(row);
            });
        } catch (error) {
            console.error('Erro ao carregar equipamentos:', error);
        }
    }

    // Events Management
    async loadEvents() {
        try {
            const response = await this.fetchWithAuth('/eventos?size=50&sort=dataEvento,desc');
            const events = response.content || [];
            
            const tbody = document.getElementById('events-table');
            tbody.innerHTML = '';

            events.forEach(event => {
                const row = document.createElement('tr');
                row.innerHTML = `
                    <td>${this.formatDateTime(event.dataEvento)}</td>
                    <td>${event.pessoa?.nome || 'N/A'}</td>
                    <td>${event.equipamento?.nome || 'N/A'}</td>
                    <td>${event.tipoEvento}</td>
                    <td>${event.metodoAcesso || 'N/A'}</td>
                    <td>
                        <span class="badge ${event.sucesso ? 'bg-success' : 'bg-danger'}">
                            ${event.sucesso ? 'Sucesso' : 'Falha'}
                        </span>
                    </td>
                `;
                tbody.appendChild(row);
            });
        } catch (error) {
            console.error('Erro ao carregar eventos:', error);
        }
    }

    // Modal Functions
    showAddPersonModal() {
        const modal = new bootstrap.Modal(document.getElementById('addPersonModal'));
        modal.show();
    }

    showAddEquipmentModal() {
        // Implementar modal de equipamento
        console.log('Mostrar modal de equipamento');
    }

    // Photo Capture
    async capturePhoto() {
        const modal = new bootstrap.Modal(document.getElementById('photoCaptureModal'));
        modal.show();
        
        try {
            this.cameraStream = await navigator.mediaDevices.getUserMedia({ 
                video: { 
                    width: 640, 
                    height: 480,
                    facingMode: 'user'
                } 
            });
            
            const video = document.getElementById('camera-video');
            video.srcObject = this.cameraStream;
        } catch (error) {
            console.error('Erro ao acessar câmera:', error);
            alert('Erro ao acessar a câmera. Verifique as permissões.');
        }
    }

    capturePhotoFromCamera() {
        const video = document.getElementById('camera-video');
        const canvas = document.getElementById('photo-canvas');
        const ctx = canvas.getContext('2d');
        
        canvas.width = video.videoWidth;
        canvas.height = video.videoHeight;
        
        ctx.drawImage(video, 0, 0);
        
        const imageData = canvas.toDataURL('image/jpeg', 0.8);
        this.handlePhotoUpload(imageData);
        
        this.stopCamera();
        bootstrap.Modal.getInstance(document.getElementById('photoCaptureModal')).hide();
    }

    stopCamera() {
        if (this.cameraStream) {
            this.cameraStream.getTracks().forEach(track => track.stop());
            this.cameraStream = null;
        }
    }

    handlePhotoUpload(file) {
        if (file) {
            const reader = new FileReader();
            reader.onload = (e) => {
                this.displayPhotoPreview(e.target.result);
            };
            reader.readAsDataURL(file);
        }
    }

    displayPhotoPreview(imageData) {
        const preview = document.getElementById('photo-preview');
        preview.innerHTML = `<img src="${imageData}" alt="Preview">`;
    }

    // API Functions
    async fetchWithAuth(url) {
        const token = localStorage.getItem('accessToken');
        const response = await fetch(`${this.apiBaseUrl}${url}`, {
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            }
        });

        if (!response.ok) {
            if (response.status === 401) {
                this.logout();
                throw new Error('Não autorizado');
            }
            throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        }

        return await response.json();
    }

    async postWithAuth(url, data) {
        const token = localStorage.getItem('accessToken');
        const response = await fetch(`${this.apiBaseUrl}${url}`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        });

        if (!response.ok) {
            if (response.status === 401) {
                this.logout();
                throw new Error('Não autorizado');
            }
            throw new Error(`HTTP ${response.status}: ${response.statusText}`);
        }

        return await response.json();
    }

    // Utility Functions
    formatDateTime(dateString) {
        if (!dateString) return 'N/A';
        const date = new Date(dateString);
        return date.toLocaleString('pt-BR');
    }

    formatCPF(cpf) {
        if (!cpf) return 'N/A';
        return cpf.replace(/(\d{3})(\d{3})(\d{3})(\d{2})/, '$1.$2.$3-$4');
    }

    getQualityClass(score) {
        if (!score) return 'poor';
        if (score >= 0.8) return 'excellent';
        if (score >= 0.6) return 'good';
        if (score >= 0.4) return 'fair';
        return 'poor';
    }

    debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    }

    // Person CRUD
    async savePerson() {
        const formData = {
            nome: document.getElementById('person-name').value,
            cpf: document.getElementById('person-cpf').value,
            telefone: document.getElementById('person-phone').value,
            email: document.getElementById('person-email').value,
            tipoPessoa: document.getElementById('person-type').value,
            dataNascimento: document.getElementById('person-birth').value,
            observacoes: document.getElementById('person-notes').value
        };

        try {
            await this.postWithAuth('/pessoas', formData);
            bootstrap.Modal.getInstance(document.getElementById('addPersonModal')).hide();
            this.loadPeople();
            this.showAlert('Pessoa cadastrada com sucesso!', 'success');
        } catch (error) {
            console.error('Erro ao salvar pessoa:', error);
            this.showAlert('Erro ao cadastrar pessoa: ' + error.message, 'danger');
        }
    }

    async editPerson(id) {
        // Implementar edição de pessoa
        console.log('Editar pessoa:', id);
    }

    async deletePerson(id) {
        if (confirm('Tem certeza que deseja excluir esta pessoa?')) {
            try {
                await this.fetchWithAuth(`/pessoas/${id}`, { method: 'DELETE' });
                this.loadPeople();
                this.showAlert('Pessoa excluída com sucesso!', 'success');
            } catch (error) {
                console.error('Erro ao excluir pessoa:', error);
                this.showAlert('Erro ao excluir pessoa: ' + error.message, 'danger');
            }
        }
    }

    // Equipment Functions
    async testEquipment(id) {
        try {
            const response = await this.fetchWithAuth(`/equipamentos/${id}/test`);
            this.showAlert('Teste de conexão realizado com sucesso!', 'success');
            this.loadEquipments();
        } catch (error) {
            console.error('Erro ao testar equipamento:', error);
            this.showAlert('Erro ao testar equipamento: ' + error.message, 'danger');
        }
    }

    async editEquipment(id) {
        // Implementar edição de equipamento
        console.log('Editar equipamento:', id);
    }

    // Export Functions
    async exportEvents() {
        try {
            const response = await this.fetchWithAuth('/eventos/export');
            const blob = new Blob([response], { type: 'application/csv' });
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `eventos_${new Date().toISOString().split('T')[0]}.csv`;
            a.click();
            window.URL.revokeObjectURL(url);
        } catch (error) {
            console.error('Erro ao exportar eventos:', error);
            this.showAlert('Erro ao exportar eventos: ' + error.message, 'danger');
        }
    }

    // Alert System
    showAlert(message, type = 'info') {
        const alertDiv = document.createElement('div');
        alertDiv.className = `alert alert-${type} alert-dismissible fade show position-fixed`;
        alertDiv.style.top = '20px';
        alertDiv.style.right = '20px';
        alertDiv.style.zIndex = '9999';
        alertDiv.innerHTML = `
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        `;
        
        document.body.appendChild(alertDiv);
        
        setTimeout(() => {
            if (alertDiv.parentNode) {
                alertDiv.parentNode.removeChild(alertDiv);
            }
        }, 5000);
    }
}

// Initialize app
const app = new ControleAcessoApp();

// Global functions for HTML onclick events
function logout() {
    app.logout();
}

function showAddPersonModal() {
    app.showAddPersonModal();
}

function showAddEquipmentModal() {
    app.showAddEquipmentModal();
}

function capturePhoto() {
    app.capturePhoto();
}

function capturePhotoFromCamera() {
    app.capturePhotoFromCamera();
}

function stopCamera() {
    app.stopCamera();
}

function savePerson() {
    app.savePerson();
}

function searchPeople() {
    app.searchPeople();
}

function filterEvents() {
    app.loadEvents();
}

function exportEvents() {
    app.exportEvents();
}