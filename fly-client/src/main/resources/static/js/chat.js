
const state = {
    // 로딩 중인지 여부를 저장하는 상태 객체, 중복 전송 방지에 사용
    isLoading: false,
};

const chatContainer = document.getElementById('chatContainer');  // 체팅 메시지들이 쌓이는 컨테이너 요소
const messageInput = document.getElementById('messageInput');    // 사용자가 텍스트를 입력하는 textarea
const sendBtn = document.getElementById('sendBtn');              // 전송 버튼
const modelSelect = document.getElementById('modelSelect');      // AI 모델을 선택하는 드롭다운
const welcome = document.getElementById('welcome');              // 처음 화면에 보이는 환영 메시지, 첫 전송 시 숨김 처리

const examples = [
    '광주에서 제주 가는 내일 항공편 알려줘',
    '오후 2시 이후 광주→제주 내일 항공편',
    '김포에서 제주 모레 5만원 이하 항공편',
    '내일 광주→제주 항공사별 항공편 보여줘',
];

// HTML이 전부 로드된 후 아래 코드를 실행
document.addEventListener('DOMContentLoaded', () => {
    // .chip 클래스를 가진 버튼들을 모두 선택해서 순서대로 반복
    document.querySelectorAll('.chip').forEach((chip, i) => {
        // 칩 클릭 시, 해당 인덱스의 예시 문구를 입력창에 넣고 포커스 이동
        chip.addEventListener('click', () => {
            messageInput.value = examples[i];
            messageInput.focus();
        });
    });

    // 전송 버튼 클릭 시 sendMessage 함수 호출
    sendBtn.addEventListener('click', sendMessage);

    // 키보드 key를 뗄 때 마다 실행
    messageInput.addEventListener('keyup', (e) => {
        /*
        e: 브라우저 이벤트 발생 시 자동으로 넘겨주는 정보 객체
        e.key: 어떤 키를 누르고 있는지
        e.shiftKey: Shift를 누르고 있는지
        e.isComposing: 한글 조합 중인지
         */
        if (e.key === 'Enter' // Enter key이고
            && !e.shiftKey    // Shift + Enter가 아니며
            && !e.isComposing // 한글 조합 중이 아닐 때만 통과
        ) {
            e.preventDefault();  // 기본 줄바꿈 동작을 막음
            sendMessage();       // 메시지 전송 실행
        }
    });

    // 입력 내용이 바뀔 때 마다 실행 (높이 자동 조절용)
    messageInput.addEventListener('input', () => {
        // 높이를 일단 최소값으로 초기화 (스크롤 높이 재계산을 위해)
        messageInput.style.height = '22px';
        // 실제 내용의 높이를 측정
        const scrollHeight = messageInput.scrollHeight;

        if (scrollHeight > 120) {
            // 내용이 120px를 넘으면 고정하고 스크롤 활성화
            messageInput.style.height = '120px';
            messageInput.style.overflowY = 'auto';
        } else {
            // 120px 이하면 내용에 맞게 높이 조절, 스크롤 숨김
            messageInput.style.height = scrollHeight + 'px';
            messageInput.style.overflowY = 'hidden';
        }
    });
});

// 비동기 함수, API 응답을 기다려야 하기 때문에 async 사용
async function sendMessage() {

    // 입력값 앞뒤 공백 제거, 비어 있거나 로딩 중이면 아무것도 안함
    const message = messageInput.value.trim();
    if (!message || state.isLoading) {
        return;
    }

    // 현재 선택된 모델명을 가져옴
    const model = modelSelect.value;

    // 환영 화면이 있으면 숨김 처리
    if (welcome) {
        welcome.style.display = 'none';
    }

    // 사용자 말풍선을 체팅창에 추가
    appendMessage('user', message);
    // 입력창 비우고 높이 초기화
    messageInput.value = '';
    messageInput.style.height = 'auto';

    // 로딩 상태로 전환하고 전송 버튼 비활성화 (중복 전송 방지)
    state.isLoading = true;
    sendBtn.disabled = true;

    // `...` 타이핑 애니메이션을 체팅창에 추가
    const typingEl = appendTyping();

    try {
        // 서버에 GET 요청. encodeURIComponent로 한글/특수문자를 URL에 안전하게 인코딩
        const response = await fetch(
            `/api/chat?message=${encodeURIComponent(message)}&model=${model}`
        );

        // HTTP 상태코드가 200번대가 아니면 에러 발생
        if (!response.ok) {
            throw new Error(`서버 오류: ${response.status}`);
        }

        // 응답 본문을 텍스트로 변환
        const text = await response.text();

        // 타이핑 에니메이션 제거 후 AI 응답 말풍선 추가
        typingEl.remove();
        appendMessage('ai', text);

    } catch (err) {
        // 에러 발생 시 타이핑 제거 후 에러메시지 표시
        typingEl.remove();
        appendMessage('ai', `오류가 발생했습니다: ${err.message}`);
    } finally {
        // 로딩 해제, 버튼 활성화, 입력창 포커스 복귀
        state.isLoading = false;
        sendBtn.disabled = false;
        messageInput.focus();
    }
}

// role은 `user` or `ai`
function appendMessage(role, text) {

    // 메시지 전체 wrapper div 생성, role에 따라 클래스가 달라져 좌/우 배치 결정
    const msgEl = document.createElement('div');
    msgEl.className = `message ${role}`; // <>

    // 아바타 div 생성, AI면 ✈, 사용자면 `나`
    const avatarEl = document.createElement('div');
    avatarEl.className = `avatar ${role}`;
    avatarEl.textContent = role === 'ai' ? '✈' : '나';

    // 말풍성 div 생성, 텍스트를 마크다운 변환 후 HTML로 삽입
    const bubbleEl = document.createElement('div');
    bubbleEl.className = 'bubble';
    bubbleEl.innerHTML = renderMarkdown(text);

    // 아바타 -> 말풀선 순으로 조립 후 체팅 컨테이너에 추가
    msgEl.appendChild(avatarEl);
    msgEl.appendChild(bubbleEl);
    chatContainer.appendChild(msgEl);

    // 화면을 맨 아래로 스크롤, 생성된 요소 반환 (나중에 제거 할 수 있음)
    scrollToBottom();
    return msgEl;
}

// `...` 타이핑 애니메이션 div 생성, CSS 애니메이션으로 움직임 처리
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

function scrollToBottom() {
    /*
    scrollTop: 현재 얼마나 스크롤 됐는지 위치값
    scrollHeight: 컨테이너 안에 있는 전체 내용의 높이 (스크롤 포함)
    이 둘을 같게 만들면, 스크롤이 맨 아래로 이동함
    새 메시지가 추가될 때마다 이 함수를 호출해서, 항상 가장 최근 메시지가 보이도록 유지함
     */
    chatContainer.scrollTop = chatContainer.scrollHeight;
}

function renderMarkdown(text) {
    if (!text) {
        return '';
    }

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