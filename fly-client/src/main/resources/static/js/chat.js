// ── 상태 관리 ──
const state = {
    isLoading: false,
};

// ── DOM 요소 ──
const chatContainer = document.getElementById('chatContainer');
const messageInput = document.getElementById('messageInput');
const sendBtn = document.getElementById('sendBtn');
const modelSelect = document.getElementById('modelSelect');
const welcome = document.getElementById('welcome');

// ── 예시 질문 ──
const examples = [
    '광주에서 제주 가는 내일 항공편 알려줘',
    '오후 2시 이후 광주→제주 내일 항공편',
    '김포에서 제주 모레 5만원 이하 항공편',
    '내일 광주→제주 항공사별 항공편 보여줘',
];

// ── 초기화 ──
document.addEventListener('DOMContentLoaded', () => {
    // 예시 칩 클릭
    document.querySelectorAll('.chip').forEach((chip, i) => {
        chip.addEventListener('click', () => {
            messageInput.value = examples[i];
            messageInput.focus();
        });
    });

    // 전송 버튼
    sendBtn.addEventListener('click', sendMessage);

    // 엔터키 전송 (Shift+Enter는 줄바꿈)
    messageInput.addEventListener('keyup', (e) => {
        if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
            e.preventDefault();
            sendMessage();
        }
    });

    // textarea 자동 높이
    messageInput.addEventListener('input', () => {
        messageInput.style.height = '22px';
        const scrollHeight = messageInput.scrollHeight;
        if (scrollHeight > 120) {
            messageInput.style.height = '120px';
            messageInput.style.overflowY = 'auto';
        } else {
            messageInput.style.height = scrollHeight + 'px';
            messageInput.style.overflowY = 'hidden';
        }
    });
});

// ── 메시지 전송 ──
async function sendMessage() {
    const message = messageInput.value.trim();
    if (!message || state.isLoading) return;

    const model = modelSelect.value;

    // 웰컴 화면 숨기기
    if (welcome) welcome.style.display = 'none';

    // 사용자 메시지 추가
    appendMessage('user', message);
    messageInput.value = '';
    messageInput.style.height = 'auto';

    // 로딩 상태
    state.isLoading = true;
    sendBtn.disabled = true;
    const typingEl = appendTyping();

    try {
        const response = await fetch(
            `/api/chat?message=${encodeURIComponent(message)}&model=${model}`
        );

        if (!response.ok) throw new Error(`서버 오류: ${response.status}`);

        const text = await response.text();
        typingEl.remove();
        appendMessage('ai', text);

    } catch (err) {
        typingEl.remove();
        appendMessage('ai', `오류가 발생했습니다: ${err.message}`);
    } finally {
        state.isLoading = false;
        sendBtn.disabled = false;
        messageInput.focus();
    }
}

// ── 메시지 DOM 추가 ──
function appendMessage(role, text) {
    const msgEl = document.createElement('div');
    msgEl.className = `message ${role}`;

    const avatarEl = document.createElement('div');
    avatarEl.className = `avatar ${role}`;
    avatarEl.textContent = role === 'ai' ? '✈' : '나';

    const bubbleEl = document.createElement('div');
    bubbleEl.className = 'bubble';
    bubbleEl.innerHTML = renderMarkdown(text);

    msgEl.appendChild(avatarEl);
    msgEl.appendChild(bubbleEl);
    chatContainer.appendChild(msgEl);

    scrollToBottom();
    return msgEl;
}

// ── 타이핑 인디케이터 ──
function appendTyping() {
    const msgEl = document.createElement('div');
    msgEl.className = 'message ai';

    const avatarEl = document.createElement('div');
    avatarEl.className = 'avatar ai';
    avatarEl.textContent = '✈';

    const typingEl = document.createElement('div');
    typingEl.className = 'typing';
    typingEl.innerHTML = '<span></span><span></span><span></span>';

    msgEl.appendChild(avatarEl);
    msgEl.appendChild(typingEl);
    chatContainer.appendChild(msgEl);

    scrollToBottom();
    return msgEl;
}

// ── 스크롤 ──
function scrollToBottom() {
    chatContainer.scrollTop = chatContainer.scrollHeight;
}

// ── 마크다운 렌더링 (간단 버전) ──
function renderMarkdown(text) {
    if (!text) return '';

    return text
        // 헤딩
        .replace(/^### (.+)$/gm, '<h3>$1</h3>')
        .replace(/^## (.+)$/gm, '<h3>$1</h3>')
        .replace(/^# (.+)$/gm, '<h3>$1</h3>')
        // 굵게
        .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
        // 이탤릭
        .replace(/\*(.+?)\*/g, '<em>$1</em>')
        // 코드
        .replace(/`(.+?)`/g, '<code>$1</code>')
        // 테이블 헤더
        .replace(/^\|(.+)\|$/gm, (match, content) => {
            const cells = content.split('|').map(c => c.trim());
            return '<table>' + cells.map(c => `<th>${c}</th>`).join('') + '</table>';
        })
        // 구분선 (테이블 구분) 제거
        .replace(/^\|[-\s|]+\|$/gm, '')
        // 리스트
        .replace(/^[-*] (.+)$/gm, '<li>$1</li>')
        .replace(/(<li>.*<\/li>)/s, '<ul>$1</ul>')
        // 줄바꿈
        .replace(/\n\n/g, '</p><p>')
        .replace(/\n/g, '<br>');
}