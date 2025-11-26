// Sistema de Notificações (Toasts)
const Toast = {
    show: function(message, type = 'info', duration = 3000) {
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.innerHTML = `
            <div class="toast-content">
                <i class="fa-solid ${this.getIcon(type)}"></i>
                <span>${message}</span>
            </div>
            <button class="toast-close" onclick="this.parentElement.remove()">
                <i class="fa-solid fa-times"></i>
            </button>
        `;
        
        const container = this.getContainer();
        container.appendChild(toast);
        
        setTimeout(() => {
            toast.classList.add('show');
        }, 10);
        
        setTimeout(() => {
            toast.classList.remove('show');
            setTimeout(() => toast.remove(), 300);
        }, duration);
    },
    
    getIcon: function(type) {
        const icons = {
            success: 'fa-circle-check',
            error: 'fa-circle-exclamation',
            warning: 'fa-triangle-exclamation',
            info: 'fa-circle-info'
        };
        return icons[type] || icons.info;
    },
    
    getContainer: function() {
        let container = document.getElementById('toast-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'toast-container';
            container.className = 'toast-container';
            document.body.appendChild(container);
        }
        return container;
    },
    
    success: function(message) { this.show(message, 'success'); },
    error: function(message) { this.show(message, 'error'); },
    warning: function(message) { this.show(message, 'warning'); },
    info: function(message) { this.show(message, 'info'); }
};

// Loading Spinner
const Loading = {
    show: function(element = null) {
        const spinner = document.createElement('div');
        spinner.className = 'loading-spinner';
        spinner.innerHTML = '<div class="spinner"></div>';
        spinner.id = 'global-loading';
        
        if (element) {
            element.style.position = 'relative';
            element.appendChild(spinner);
        } else {
            document.body.appendChild(spinner);
        }
    },
    
    hide: function() {
        const spinner = document.getElementById('global-loading');
        if (spinner) {
            spinner.remove();
        }
        document.querySelectorAll('.loading-spinner').forEach(s => s.remove());
    }
};

// Função de Debounce
function debounce(func, wait) {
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

// Validação de Formulários
const Validator = {
    validateCPF: function(cpf) {
        cpf = cpf.replace(/\D/g, '');
        if (cpf.length !== 11) return false;
        if (/^(\d)\1+$/.test(cpf)) return false;
        
        let sum = 0;
        for (let i = 0; i <9; i++) {
            sum += parseInt(cpf.charAt(i)) * (10 - i);
        }
        let digit = 11 - (sum % 11);
        if (digit >= 10) digit = 0;
        if (digit !== parseInt(cpf.charAt(9))) return false;
        
        sum = 0;
        for (let i = 0; i < 10; i++) {
            sum += parseInt(cpf.charAt(i)) * (11 - i);
        }
        digit = 11 - (sum % 11);
        if (digit >= 10) digit = 0;
        if (digit !== parseInt(cpf.charAt(10))) return false;
        
        return true;
    },
    
    validateEmail: function(email) {
        return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
    },
    
    validateField: function(field, rules) {
        const value = field.value.trim();
        const errors = [];
        
        rules.forEach(rule => {
            switch(rule.type) {
                case 'required':
                    if (!value) errors.push(rule.message || 'Este campo é obrigatório');
                    break;
                case 'minLength':
                    if (value.length < rule.value) {
                        errors.push(rule.message || `Mínimo de ${rule.value} caracteres`);
                    }
                    break;
                case 'maxLength':
                    if (value.length > rule.value) {
                        errors.push(rule.message || `Máximo de ${rule.value} caracteres`);
                    }
                    break;
                case 'email':
                    if (value && !this.validateEmail(value)) {
                        errors.push(rule.message || 'Email inválido');
                    }
                    break;
                case 'cpf':
                    if (value && !this.validateCPF(value)) {
                        errors.push(rule.message || 'CPF inválido');
                    }
                    break;
                case 'number':
                    if (value && isNaN(value)) {
                        errors.push(rule.message || 'Apenas números');
                    }
                    break;
            }
        });
        
        return errors;
    },
    
    showFieldError: function(field, errors) {
        this.clearFieldError(field);
        
        if (errors.length > 0) {
            field.classList.add('error');
            const errorDiv = document.createElement('div');
            errorDiv.className = 'field-error';
            errorDiv.innerHTML = `<i class="fa-solid fa-circle-exclamation"></i> ${errors[0]}`;
            field.parentElement.appendChild(errorDiv);
        } else {
            field.classList.remove('error');
            field.classList.add('valid');
        }
    },
    
    clearFieldError: function(field) {
        field.classList.remove('error', 'valid');
        const errorDiv = field.parentElement.querySelector('.field-error');
        if (errorDiv) errorDiv.remove();
    }
};

// Confirmação de Ação
const Confirm = {
    show: function(message, callback) {
        const modal = document.createElement('div');
        modal.className = 'confirm-modal';
        modal.innerHTML = `
            <div class="confirm-content">
                <div class="confirm-icon">
                    <i class="fa-solid fa-triangle-exclamation"></i>
                </div>
                <h3>Confirmação</h3>
                <p>${message}</p>
                <div class="confirm-buttons">
                    <button class="btn btn-secondary" onclick="this.closest('.confirm-modal').remove()">
                        <i class="fa-solid fa-times"></i> Cancelar
                    </button>
                    <button class="btn btn-danger" onclick="
                        const modal = this.closest('.confirm-modal');
                        modal.remove();
                        if (typeof ${callback.name} === 'function') ${callback.name}();
                    ">
                        <i class="fa-solid fa-check"></i> Confirmar
                    </button>
                </div>
            </div>
        `;
        document.body.appendChild(modal);
        
        const confirmBtn = modal.querySelector('.btn-danger');
        confirmBtn.onclick = function() {
            modal.remove();
            callback();
        };
    }
};

// Exportar para PDF (usando html2canvas e jsPDF)
async function exportToPDF(elementId, filename = 'relatorio.pdf') {
    Loading.show();
    try {
        const element = document.getElementById(elementId);
        const { default: html2canvas } = await import('https://cdnjs.cloudflare.com/ajax/libs/html2canvas/1.4.1/html2canvas.min.js');
        const { default: jsPDF } = await import('https://cdnjs.cloudflare.com/ajax/libs/jspdf/2.5.1/jspdf.umd.min.js');
        
        const canvas = await html2canvas(element, {
            scale: 2,
            useCORS: true
        });
        
        const imgData = canvas.toDataURL('image/png');
        const pdf = new jsPDF.jsPDF('p', 'mm', 'a4');
        const pdfWidth = pdf.internal.pageSize.getWidth();
        const pdfHeight = (canvas.height * pdfWidth) / canvas.width;
        
        pdf.addImage(imgData, 'PNG', 0, 0, pdfWidth, pdfHeight);
        pdf.save(filename);
        
        Toast.success('Relatório exportado com sucesso!');
    } catch (error) {
        console.error('Erro ao exportar PDF:', error);
        Toast.error('Erro ao exportar PDF. Tente novamente.');
    } finally {
        Loading.hide();
    }
}

// Paginação
function setupPagination(tableId, itemsPerPage = 10) {
    const table = document.querySelector(`#${tableId} tbody`);
    if (!table) return;
    
    const rows = Array.from(table.querySelectorAll('tr'));
    const totalPages = Math.ceil(rows.length / itemsPerPage);
    let currentPage = 1;
    
    function showPage(page) {
        const start = (page - 1) * itemsPerPage;
        const end = start + itemsPerPage;
        
        rows.forEach((row, index) => {
            if (index >= start && index < end) {
                row.style.display = '';
            } else {
                row.style.display = 'none';
            }
        });
        
        updatePaginationControls();
    }
    
    function updatePaginationControls() {
        let pagination = document.getElementById(`${tableId}-pagination`);
        if (!pagination) {
            pagination = document.createElement('div');
            pagination.id = `${tableId}-pagination`;
            pagination.className = 'pagination';
            table.parentElement.appendChild(pagination);
        }
        
        pagination.innerHTML = `
            <button class="pagination-btn" ${currentPage === 1 ? 'disabled' : ''} onclick="window.paginationPrev('${tableId}')">
                <i class="fa-solid fa-chevron-left"></i>
            </button>
            <span class="pagination-info">Página ${currentPage} de ${totalPages}</span>
            <button class="pagination-btn" ${currentPage === totalPages ? 'disabled' : ''} onclick="window.paginationNext('${tableId}')">
                <i class="fa-solid fa-chevron-right"></i>
            </button>
        `;
    }
    
    window[`paginationPrev${tableId}`] = function() {
        if (currentPage > 1) {
            currentPage--;
            showPage(currentPage);
        }
    };
    
    window[`paginationNext${tableId}`] = function() {
        if (currentPage < totalPages) {
            currentPage++;
            showPage(currentPage);
        }
    };
    
    window.paginationPrev = function(id) {
        window[`paginationPrev${id}`]();
    };
    
    window.paginationNext = function(id) {
        window[`paginationNext${id}`]();
    };
    
    showPage(1);
}

