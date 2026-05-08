(function () {
    const ruToEnMap = {
        'й': 'q', 'ц': 'w', 'у': 'e', 'к': 'r', 'е': 't', 'н': 'y', 'г': 'u', 'ш': 'i', 'щ': 'o', 'з': 'p',
        'х': '[', 'ъ': ']',
        'ф': 'a', 'ы': 's', 'в': 'd', 'а': 'f', 'п': 'g', 'р': 'h', 'о': 'j', 'л': 'k', 'д': 'l',
        'ж': ':', 'э': "'",
        'я': 'z', 'ч': 'x', 'с': 'c', 'м': 'v', 'и': 'b', 'т': 'n', 'ь': 'm', 'б': ',', 'ю': '.',
        'Й': 'Q', 'Ц': 'W', 'У': 'E', 'К': 'R', 'Е': 'T', 'Н': 'Y', 'Г': 'U', 'Ш': 'I', 'Щ': 'O', 'З': 'P',
        'Х': '{', 'Ъ': '}',
        'Ф': 'A', 'Ы': 'S', 'В': 'D', 'А': 'F', 'П': 'G', 'Р': 'H', 'О': 'J', 'Л': 'K', 'Д': 'L',
        'Ж': ':', 'Э': '"',
        'Я': 'Z', 'Ч': 'X', 'С': 'C', 'М': 'V', 'И': 'B', 'Т': 'N', 'Ь': 'M', 'Б': '<', 'Ю': '>',
        '.': '/',
        ',': '?'
    };

    const layoutMap = {
        'й': 'Q', 'ц': 'W', 'у': 'E', 'к': 'R', 'е': 'T', 'н': 'Y', 'г': 'U', 'ш': 'I', 'щ': 'O', 'з': 'P', 'х': '[', 'ъ': ']',
        'ф': 'A', 'ы': 'S', 'в': 'D', 'а': 'F', 'п': 'G', 'р': 'H', 'о': 'J', 'л': 'K', 'д': 'L', 'ж': ':', 'э': "'",
        'я': 'Z', 'ч': 'X', 'с': 'C', 'м': 'V', 'и': 'B', 'т': 'N', 'ь': 'M', 'б': ',', 'ю': '.'
    };

    function convertRuLayoutToEn(value) {
        if (!value) {
            return '';
        }

        return Array.from(value).map(char => ruToEnMap[char] || char).join('');
    }

    function attachBarcodeNormalizer(input) {
        if (!input) {
            return;
        }

        function normalizeValue() {
            const selectionStart = input.selectionStart;
            const selectionEnd = input.selectionEnd;
            const convertedValue = convertRuLayoutToEn(input.value);
            if (input.value !== convertedValue) {
                input.value = convertedValue;
                if (selectionStart != null && selectionEnd != null) {
                    input.setSelectionRange(selectionStart, selectionEnd);
                }
            }
        }

        input.addEventListener('input', normalizeValue);
        input.addEventListener('change', normalizeValue);
        input.addEventListener('paste', () => {
            setTimeout(normalizeValue, 0);
        });
    }

    function normalizeScannerText(text) {
        if (!text) {
            return '';
        }

        return Array.from(text.trim())
            .map(char => {
                const lower = char.toLowerCase();
                if (layoutMap[lower]) {
                    return layoutMap[lower];
                }
                return char.toUpperCase();
            })
            .join('')
            .replace(/\s+/g, '');
    }

    function charFromCode(code) {
        if (!code) {
            return null;
        }
        if (code.startsWith('Digit')) {
            return code.slice(5);
        }
        if (code.startsWith('Numpad')) {
            const suffix = code.slice(6);
            return /^\d$/.test(suffix) ? suffix : null;
        }
        if (code.startsWith('Key')) {
            return code.slice(3).toUpperCase();
        }

        const specialMap = {
            Minus: '-',
            NumpadSubtract: '-',
            Equal: '=',
            NumpadAdd: '+',
            BracketLeft: '[',
            BracketRight: ']',
            Semicolon: ':',
            Quote: "'",
            Comma: ',',
            Period: '.',
            Slash: '/',
            Backslash: '\\'
        };
        return specialMap[code] || null;
    }

    function attachScannerInput(input, options) {
        if (!input) {
            return;
        }

        const settings = options || {};
        const scanDelay = settings.scanDelay || 80;
        const globalThreshold = settings.globalThreshold || 120;
        let scanTimer = null;
        let globalBuffer = '';
        let lastGlobalKeyAt = 0;

        function notifyChange() {
            if (settings.onChange) {
                settings.onChange(input.value);
            }
        }

        function scheduleAutoScan() {
            if (!settings.onScan) {
                return;
            }
            clearTimeout(scanTimer);
            scanTimer = setTimeout(() => {
                if (input.value && input.value.trim().length >= 3) {
                    settings.onScan(input.value);
                }
            }, scanDelay);
        }

        function processScannedValue(rawValue) {
            const normalizedValue = normalizeScannerText(rawValue);
            if (!normalizedValue || normalizedValue.length < 3) {
                return;
            }

            input.value = normalizedValue;
            notifyChange();
            if (settings.onEnter) {
                settings.onEnter(input.value);
            } else if (settings.onScan) {
                settings.onScan(input.value);
            }
        }

        function resetGlobalBuffer() {
            globalBuffer = '';
            lastGlobalKeyAt = 0;
        }

        input.addEventListener('keydown', event => {
            if (event.ctrlKey || event.altKey || event.metaKey) {
                return;
            }

            if (event.key === 'Enter') {
                event.preventDefault();
                clearTimeout(scanTimer);
                processScannedValue(input.value);
                return;
            }

            if (event.key === 'Backspace') {
                event.preventDefault();
                input.value = input.value.slice(0, -1);
                notifyChange();
                return;
            }

            if (event.key === 'Escape') {
                event.preventDefault();
                input.value = '';
                clearTimeout(scanTimer);
                notifyChange();
                return;
            }

            const char = charFromCode(event.code);
            if (!char) {
                return;
            }

            event.preventDefault();
            input.value += char;
            notifyChange();
            scheduleAutoScan();
        });

        input.addEventListener('paste', event => {
            const clipboardText = event.clipboardData ? event.clipboardData.getData('text') : '';
            if (!clipboardText) {
                return;
            }
            event.preventDefault();
            input.value += normalizeScannerText(clipboardText);
            notifyChange();
            scheduleAutoScan();
        });

        input.addEventListener('input', () => {
            input.value = normalizeScannerText(input.value);
            notifyChange();
            scheduleAutoScan();
        });

        input.addEventListener('change', () => {
            input.value = normalizeScannerText(input.value);
            notifyChange();
            scheduleAutoScan();
        });

        if (settings.captureGlobal) {
            document.addEventListener('keydown', event => {
                if (document.activeElement === input || event.ctrlKey || event.altKey || event.metaKey) {
                    return;
                }

                const now = Date.now();
                if (lastGlobalKeyAt && now - lastGlobalKeyAt > globalThreshold) {
                    resetGlobalBuffer();
                }

                if (event.key === 'Enter') {
                    if (globalBuffer.length >= 3) {
                        event.preventDefault();
                        processScannedValue(globalBuffer);
                        resetGlobalBuffer();
                    }
                    return;
                }

                if (event.key === 'Escape') {
                    resetGlobalBuffer();
                    return;
                }

                const char = charFromCode(event.code) || (event.key && event.key.length === 1 ? event.key : null);
                if (!char) {
                    return;
                }

                globalBuffer += char;
                lastGlobalKeyAt = now;
                clearTimeout(scanTimer);
                scanTimer = setTimeout(() => {
                    if (globalBuffer.length >= 3) {
                        processScannedValue(globalBuffer);
                    }
                    resetGlobalBuffer();
                }, scanDelay);
            }, true);
        }
    }

    window.StoreScanner = {
        attach: attachScannerInput,
        normalize: normalizeScannerText,
        convertRuLayoutToEn: convertRuLayoutToEn,
        attachBarcodeNormalizer: attachBarcodeNormalizer
    };
})();
