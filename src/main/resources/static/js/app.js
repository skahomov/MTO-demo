/**
 * Реестр МТО — Глобальный JavaScript
 * Файл: app.js
 *
 * Инициализирует: навигацию, фильтры, экспорт XLSX, галерею, загрузку файлов
 */
(function() {
    'use strict';

    // ========================================
    // УТИЛИТЫ
    // ========================================

    const Utils = {
        // Форматирование размера файла
        formatSizeBytes(bytes) {
            if (!bytes) return '';
            if (bytes < 1024) return bytes + ' Б';
            if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' КБ';
            return (bytes / (1024 * 1024)).toFixed(2) + ' МБ';
        },

        // Экранирование HTML
        escapeHtml(text) {
            const div = document.createElement('div');
            div.textContent = text;
            return div.innerHTML;
        },

        // Получение параметров из URL
        getUrlParam(name) {
            const params = new URLSearchParams(window.location.search);
            return params.get(name);
        },

        // Проверка на пустое значение
        isEmpty(value) {
            return value === null || value === undefined || value.trim() === '';
        }
    };

    // ========================================
    // НАВИГАЦИЯ
    // ========================================

    const Navigation = {

        init() {
            this.initBackLink();
            this.initSaveReturnUrl();
        },

        // Обработка кнопки "Назад" с sessionStorage
        initBackLink() {
            const backLink = document.getElementById('backLink');
            if (!backLink) return;

            const savedUrl = sessionStorage.getItem('inventoryReturnUrl');
            if (savedUrl) {
                backLink.href = savedUrl;

                // Визуальная подсказка
                if (savedUrl.includes('/room/')) {
                    const match = savedUrl.match(/\/room\/([^/?]+)/);
                    if (match?.[1]) {
                        backLink.title = `← Назад к аудитории ${match[1]}`;
                        backLink.textContent = `← Назад к аудитории ${match[1]}`;
                    }
                } else {
                    backLink.title = '← Назад к общему списку';
                }
            }
        },

        // Сохранение URL перед переходом на страницу деталей
        initSaveReturnUrl() {
            document.querySelectorAll('a[href*="/details/"]').forEach(link => {
                link.addEventListener('click', () => {
                    sessionStorage.setItem('inventoryReturnUrl', window.location.href);
                });
            });
        }
    };

    // ========================================
    // ФИЛЬТРЫ И ПОИСК (Страница списка)
    // ========================================

    const Filters = {

        init() {
            this.initRoomSelect();
            this.initResetButton();
            this.initDateFilters();
        },

        // Селектор аудитории (поддерживает <optgroup>)
        initRoomSelect() {
            const roomSelect = document.getElementById('roomSelect');
            if (!roomSelect) return;

            // Подсвечиваем текущую аудиторию из URL-пути (например /mto/inventory/room/101)
            const pathParts = window.location.pathname.split('/');
            const roomIndex = pathParts.indexOf('room');
            if (roomIndex !== -1 && roomIndex + 1 < pathParts.length) {
                const roomNumber = decodeURIComponent(pathParts[roomIndex + 1]);
                if (roomNumber && roomNumber !== 'inventory') {
                    // Ищем совпадение среди всех <option> (включая внутри <optgroup>)
                    const matchingOption = Array.from(roomSelect.options)
                        .find(opt => opt.value === roomNumber);
                    if (matchingOption) roomSelect.value = roomNumber;
                }
            }

            // Переход при выборе аудитории
            roomSelect.addEventListener('change', function() {
                if (this.value) {
                    window.location.href = '/mto/inventory/room/' + encodeURIComponent(this.value);
                } else {
                    window.location.href = '/mto/inventory';
                }
            });
        },

        // Кнопка сброса фильтров
        initResetButton() {
            const resetBtn = document.getElementById('resetButton');
            if (!resetBtn) return;

            resetBtn.addEventListener('click', () => {
                const pathParts = window.location.pathname.split('/');
                const roomIndex = pathParts.indexOf('room');
                const baseUrl = (roomIndex !== -1 && roomIndex + 1 < pathParts.length)
                    ? `/mto/inventory/room/${pathParts[roomIndex + 1]}`
                    : '/mto/inventory';

                window.location.href = baseUrl;
            });
        },

        // Отключение пустых полей дат перед отправкой формы
        initDateFilters() {
            const form = document.querySelector('form[method="get"]');
            if (!form) return;

            form.addEventListener('submit', function(e) {
                const dateInputs = form.querySelectorAll('input[type="date"]');
                dateInputs.forEach(input => {
                    if (!input.value) input.disabled = true;
                });

                // Возвращаем в исходное состояние через тик
                setTimeout(() => {
                    dateInputs.forEach(input => input.disabled = false);
                }, 100);
            });
        }
    };

    // ========================================
    // ЭКСПОРТ В XLSX
    // ========================================

    const ExportXlsx = {

        // Описание колонок экспорта: заголовок, data-атрибут на строке, ширина столбца в Excel
        columns: [
            { header: 'Наименование оборудования', key: 'exportName',            width: 36 },
            { header: 'Кол-во (шт.)',               key: 'exportQuantity',        width: 12 },
            { header: 'Инвентарный номер',          key: 'exportInventoryNumber', width: 20 },
            { header: 'МОЛ',                        key: 'exportMol',             width: 20 },
            { header: 'Номер аудитории',            key: 'exportRoomNumber',      width: 18 },
            { header: 'Статус оборудования',        key: 'exportStatus',          width: 24 },
            { header: 'Дата начала эксплуатации',   key: 'exportStartDate',       width: 26 },
            { header: 'Дата списания',              key: 'exportWriteOffDate',    width: 18 },
            { header: 'Примечания',                 key: 'exportNotes',           width: 36 }
        ],

        init() {
            const exportBtn = document.getElementById('exportXlsxBtn');
            if (!exportBtn) return;

            exportBtn.addEventListener('click', () => this.export());
        },

        export() {
            if (typeof XLSX === 'undefined') {
                alert('Библиотека XLSX не загружена');
                return;
            }

            const table = document.getElementById('inventoryTable');
            if (!table) {
                alert('Таблица не найдена');
                return;
            }

            // Берём только строки, помеченные data-export-row="true" и видимые
            const bodyRows = Array.from(table.querySelectorAll('tbody tr'))
                .filter(row => row.offsetParent !== null)
                .filter(row => row.dataset.exportRow === 'true');

            if (bodyRows.length === 0) {
                alert('Нет данных для экспорта');
                return;
            }

            const headers = this.columns.map(col => col.header);

            // Читаем данные из data-атрибутов (camelCase версия: data-export-name → dataset.exportName)
            const dataRows = bodyRows.map(row =>
                this.columns.map(col => (row.dataset[col.key] || '').replace(/\s+/g, ' ').trim())
            );

            // Создаём лист
            const ws = XLSX.utils.aoa_to_sheet([headers, ...dataRows]);

            // Ширина столбцов
            ws['!cols'] = this.columns.map(col => ({ wch: col.width }));

            // Автофильтр на всю область данных
            ws['!autofilter'] = {
                ref: XLSX.utils.encode_range({
                    s: { r: 0, c: 0 },
                    e: { r: dataRows.length, c: headers.length - 1 }
                })
            };

            const wb = XLSX.utils.book_new();
            XLSX.utils.book_append_sheet(wb, ws, 'Реестр МТО');

            // Имя файла: суффикс аудитории если выбрана
            const now = new Date();
            const y = now.getFullYear();
            const m = String(now.getMonth() + 1).padStart(2, '0');
            const d = String(now.getDate()).padStart(2, '0');

            const pathParts = window.location.pathname.split('/');
            const roomIndex = pathParts.indexOf('room');
            const roomSuffix = (roomIndex !== -1 && roomIndex + 1 < pathParts.length)
                ? `_room-${pathParts[roomIndex + 1]}`
                : '';

            XLSX.writeFile(wb, `inventory${roomSuffix}_${y}-${m}-${d}.xlsx`);
        }
    };

    // ========================================
    // ГАЛЕРЕЯ ИЗОБРАЖЕНИЙ (Модальное окно)
    // ========================================

    const ImageGallery = {

        modal: null,
        modalImg: null,
        modalTitle: null,
        modalDetails: null,
        closeBtn: null,

        init() {
            this.modal = document.getElementById('imageModal');
            if (!this.modal) return;

            this.modalImg     = document.getElementById('modalImage');
            this.modalTitle   = document.getElementById('modalTitle');
            this.modalDetails = document.getElementById('modalDetails');
            this.closeBtn     = document.getElementById('modalCloseBtn');

            this.bindEvents();
        },

        bindEvents() {
            // Открытие по клику на карточку изображения
            document.querySelectorAll('.image-card, .image-item').forEach(card => {
                card.addEventListener('click', (e) => {
                    // Игнорируем клики по кнопке удаления
                    if (e.target.closest('.delete-image-btn, .image-delete, form')) return;

                    const src = card.dataset.src;
                    if (!src) return;

                    this.open(src, {
                        title:  card.dataset.title || 'Без названия',
                        size:   card.dataset.size ? parseInt(card.dataset.size, 10) : null,
                        width:  card.dataset.width,
                        height: card.dataset.height
                    });
                });
            });

            // Закрытие
            if (this.closeBtn) {
                this.closeBtn.addEventListener('click', () => this.close());
            }

            this.modal.addEventListener('click', (e) => {
                if (e.target === this.modal) this.close();
            });

            document.addEventListener('keydown', (e) => {
                if (e.key === 'Escape' && this.modal.style.display !== 'none') {
                    this.close();
                }
            });
        },

        open(src, meta = {}) {
            this.modalImg.src = src;
            this.modalTitle.textContent = meta.title;

            let details = '';
            if (meta.size)   details += `Размер: ${Utils.formatSizeBytes(meta.size)}`;
            if (meta.width && meta.height) {
                details += (details ? ' | ' : '') + `Разрешение: ${meta.width}×${meta.height}`;
            }
            this.modalDetails.textContent = details;

            this.modal.style.display = 'flex';
        },

        close() {
            this.modal.style.display = 'none';
            this.modalImg.src = '';
        }
    };

    // ========================================
    // ЗАГРУЗКА ФАЙЛОВ
    // ========================================

    const FileUploader = {

        // Элементы
        addBtn: null,
        hiddenInput: null,
        listContainer: null,
        listItems: null,
        submitBtn: null,
        statusEl: null,
        inventoryId: null,

        // Конфигурация
        config: {
            MAX_FILES: 15,
            MAX_SIZE_PER_FILE: 10 * 1024 * 1024,   // 10 МБ
            MAX_TOTAL_SIZE:   100 * 1024 * 1024,    // 100 МБ
            ALLOWED_TYPES: ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
        },

        // Состояние
        files: [],

        init() {
            this.addBtn = document.getElementById('addFilesBtn');
            if (!this.addBtn) return; // Страница без прав загрузки

            this.hiddenInput   = document.getElementById('hiddenFileInput');
            this.listContainer = document.getElementById('fileListContainer');
            this.listItems     = document.getElementById('fileListItems');
            this.submitBtn     = document.getElementById('submitUploadBtn');
            this.statusEl      = document.getElementById('uploadStatus');

            // inventoryId читается из скрытого поля <input id="inventoryId">
            const idEl = document.getElementById('inventoryId');
            this.inventoryId = idEl ? idEl.value : null;

            if (!this.hiddenInput || !this.submitBtn) return;

            if (!this.inventoryId) {
                console.warn('FileUploader: элемент #inventoryId не найден на странице');
                return;
            }

            this.bindEvents();
            this.updateSubmitButton();
        },

        bindEvents() {
            this.addBtn.addEventListener('click', () => this.hiddenInput.click());

            this.hiddenInput.addEventListener('change', (e) => {
                if (e.target.files?.length) {
                    this.addFiles(e.target.files);
                    e.target.value = ''; // Сброс для повторного выбора
                }
            });

            this.submitBtn.addEventListener('click', (e) => this.handleSubmit(e));
        },

        // Валидация файла
        validateFile(file) {
            if (!this.config.ALLOWED_TYPES.includes(file.type)) {
                return 'Недопустимый формат';
            }
            if (file.size > this.config.MAX_SIZE_PER_FILE) {
                return `Превышен лимит 10 МБ`;
            }
            return null;
        },

        // Добавление файлов
        addFiles(files) {
            const remaining = this.config.MAX_FILES - this.files.length;
            if (files.length > remaining) {
                alert(`Можно добавить не более ${this.config.MAX_FILES} файлов`);
                return;
            }

            Array.from(files).forEach(file => {
                const error = this.validateFile(file);
                this.files.push({
                    file,
                    valid: !error,
                    error: error || ''
                });
            });

            // Проверка общего размера
            const totalSize = this.files
                .filter(f => f.valid)
                .reduce((sum, f) => sum + f.file.size, 0);

            if (totalSize > this.config.MAX_TOTAL_SIZE) {
                alert('Общий размер файлов превышает 100 МБ');
            }

            this.renderFileList();
            this.updateSubmitButton();
        },

        // Удаление файла
        removeFile(index) {
            this.files.splice(index, 1);
            this.renderFileList();
            this.updateSubmitButton();
        },

        // Отрисовка списка
        renderFileList() {
            if (!this.listContainer || !this.listItems) return;

            if (this.files.length === 0) {
                this.listContainer.style.display = 'none';
                this.listItems.innerHTML = '';
                return;
            }

            this.listContainer.style.display = 'block';
            this.listItems.innerHTML = this.files.map((item, i) => `
                <li class="${item.valid ? 'ok' : 'error'}">
                    <span class="file-name">${Utils.escapeHtml(item.file.name)}</span>
                    <span class="file-size">${Utils.formatSizeBytes(item.file.size)}</span>
                    <span class="file-status">${item.valid ? '✔️' : '❌ ' + item.error}</span>
                    <button type="button" class="remove-file-btn" data-index="${i}" title="Удалить">✕</button>
                </li>
            `).join('');

            // Обработчики удаления
            this.listItems.querySelectorAll('.remove-file-btn').forEach(btn => {
                btn.addEventListener('click', () => {
                    this.removeFile(parseInt(btn.dataset.index, 10));
                });
            });
        },

        // Обновление кнопки отправки
        updateSubmitButton() {
            if (!this.submitBtn || !this.statusEl) return;

            const valid     = this.files.filter(f => f.valid);
            const hasErrors = this.files.some(f => !f.valid);
            const totalSize = valid.reduce((sum, f) => sum + f.file.size, 0);

            let disabled = false;
            let message  = '';

            if (valid.length === 0) {
                disabled = true;
                message  = 'Выберите файлы для загрузки';
            } else if (hasErrors) {
                disabled = true;
                message  = 'Исправьте ошибки перед загрузкой';
            } else if (totalSize > this.config.MAX_TOTAL_SIZE) {
                disabled = true;
                message  = `Превышен общий лимит 100 МБ`;
            } else {
                message = `Готово: ${valid.length} файлов, ${Utils.formatSizeBytes(totalSize)}`;
            }

            this.submitBtn.disabled      = disabled;
            this.statusEl.textContent    = message;
            this.statusEl.className      = hasErrors || totalSize > this.config.MAX_TOTAL_SIZE
                ? 'upload-status error'
                : 'upload-status';
        },

        // Отправка формы
        async handleSubmit(e) {
            e.preventDefault();
            if (this.submitBtn.disabled || !this.inventoryId) return;

            const validFiles = this.files.filter(f => f.valid).map(f => f.file);
            if (validFiles.length === 0) return;

            // Блокировка интерфейса
            this.submitBtn.disabled     = true;
            this.submitBtn.textContent  = '⏳ Загрузка...';
            this.statusEl.textContent   = 'Отправка...';

            const formData = new FormData();
            validFiles.forEach(file => formData.append('files', file));

            // CSRF-токен
            const csrfToken  = document.querySelector('meta[name="_csrf"]')?.content;
            const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

            try {
                const headers = {};
                if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;

                const response = await fetch(
                    `/mto/inventory/details/${this.inventoryId}/images`,
                    {
                        method: 'POST',
                        body:   formData,
                        headers
                    }
                );

                if (response.redirected) {
                    window.location.href = response.url;
                } else if (response.ok) {
                    window.location.href = `/mto/inventory/details/${this.inventoryId}`;
                } else {
                    throw new Error(`Ошибка ${response.status}`);
                }

            } catch (err) {
                console.error('Upload error:', err);
                this.statusEl.textContent   = 'Ошибка загрузки. Попробуйте снова.';
                this.statusEl.className     = 'upload-status error';
                this.submitBtn.disabled     = false;
                this.submitBtn.textContent  = '📤 Загрузить фото';
                this.updateSubmitButton();
            }
        }
    };

    // ========================================
    // ФОРМЫ РЕДАКТИРОВАНИЯ (Детали)
    // ========================================

    const DetailForms = {

        init() {
            this.initFormValidation();
        },

        // Простая валидация перед отправкой
        initFormValidation() {
            document.querySelectorAll('form[action*="/update"], form[action*="/room"], form[action*="/status"]').forEach(form => {
                form.addEventListener('submit', (e) => {
                    const selects = form.querySelectorAll('select');
                    selects.forEach(select => {
                        if (!select.value) {
                            e.preventDefault();
                            alert('Заполните все обязательные поля');
                            select.focus();
                        }
                    });
                });
            });
        }
    };

    // ========================================
    // ИНИЦИАЛИЗАЦИЯ
    // ========================================

    function init() {
        Navigation.init();

        // Инициализируем только если элементы есть на странице
        if (document.getElementById('inventoryTable')) {
            Filters.init();
            ExportXlsx.init();
        }

        if (document.getElementById('imageModal')) {
            ImageGallery.init();
        }

        if (document.getElementById('addFilesBtn')) {
            FileUploader.init();
        }

        if (document.querySelector('form[action*="/update"]')) {
            DetailForms.init();
        }
    }

    // Запуск после загрузки DOM
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }

})();
