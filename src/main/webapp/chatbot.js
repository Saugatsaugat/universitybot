
const ChatBot = (() => {

  const DEFAULT_CONFIG = {
    apiUrl: '/api/chat',
    suggestions: [
      'What STEM departments are there?',
      'Who leads Computer Science?',
      'Which department has the most students?',
      'What programs does Physics offer?',
    ],
    welcomeMessage:
      "Howdy! I'm the **LLM University Assistant**. " +
      "Ask me about our departments, programs, faculty, or anything else.",
  };

  let cfg = {};
  let isOpen = false;
  let isLoading = false;
  let welcomeShown = false;

  let elPanel, elMessages, elInput, elSendBtn, elSuggestions, elBadge,
      elFabIconChat, elFabIconClose;

  function renderMarkdown(raw) {
    if (!raw) return '';

    // Escape HTML first to prevent injection
    let s = raw
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;');

    // Block elements
    s = s.replace(/^### (.+)$/gm,  '<h3>$1</h3>');
    s = s.replace(/^## (.+)$/gm,   '<h2>$1</h2>');
    s = s.replace(/^# (.+)$/gm,    '<h1>$1</h1>');
    s = s.replace(/^[\-\*] (.+)$/gm, '<li>$1</li>');
    s = s.replace(/^\d+\. (.+)$/gm,  '<li>$1</li>');

    // Wrap consecutive <li> tags in <ul>
    s = s.replace(/(<li>[\s\S]+?<\/li>\n?)+/g, m => '<ul>' + m + '</ul>');

    // Inline styles
    s = s.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>');
    s = s.replace(/\*(.+?)\*/g,     '<em>$1</em>');
    s = s.replace(/`([^`]+)`/g,     '<code>$1</code>');

    // Paragraphs — split on blank lines
    const blocks = s.split(/\n{2,}/);
    s = blocks
      .map(b => b.trim())
      .filter(Boolean)
      .map(b => /^<(h[1-6]|ul|ol|li)/.test(b) ? b : '<p>' + b.replace(/\n/g, '<br>') + '</p>')
      .join('');

    return s;
  }

  // ── DOM builders ──────────────────────────────────────────────────────────
  function createFab() {
    const btn = document.createElement('button');
    btn.id = 'chat-fab';
    btn.setAttribute('aria-label', 'Open university assistant');

    elBadge = document.createElement('div');
    elBadge.className = 'chat-fab-badge';
    elBadge.textContent = '1';

    elFabIconChat = document.createElement('span');
    elFabIconChat.innerHTML = `
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"
           stroke-width="2" stroke-linecap="round" stroke-linejoin="round"
           style="color:var(--gold)">
        <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
      </svg>`;

    elFabIconClose = document.createElement('span');
    elFabIconClose.style.display = 'none';
    elFabIconClose.innerHTML = `
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"
           stroke-width="2.5" stroke-linecap="round"
           style="color:var(--gold)">
        <line x1="18" y1="6"  x2="6"  y2="18"/>
        <line x1="6"  y1="6"  x2="18" y2="18"/>
      </svg>`;

    btn.appendChild(elBadge);
    btn.appendChild(elFabIconChat);
    btn.appendChild(elFabIconClose);
    btn.addEventListener('click', toggle);
    return btn;
  }

  function createPanel() {
    const panel = document.createElement('div');
    panel.id = 'chat-panel';
    panel.setAttribute('role', 'dialog');
    panel.setAttribute('aria-label', 'University Assistant');

    panel.innerHTML = `
      <div class="chat-header">
        <div class="chat-header-avatar">LLM</div>
        <div class="chat-header-info">
          <div class="chat-header-name">University Assistant</div>
          <div class="chat-header-status">Online · Ask me anything</div>
        </div>
        <button class="chat-close-btn" aria-label="Close chat">&#x2715;</button>
      </div>`;

    panel.querySelector('.chat-close-btn').addEventListener('click', toggle);

    elMessages = document.createElement('div');
    elMessages.className = 'chat-messages';
    panel.appendChild(elMessages);

    elSuggestions = buildSuggestions();
    panel.appendChild(elSuggestions);

    panel.appendChild(buildInputRow());

    return panel;
  }

  function buildSuggestions() {
    const wrap = document.createElement('div');
    wrap.className = 'chat-suggestions';

    cfg.suggestions.forEach(text => {
      const btn = document.createElement('button');
      btn.className = 'chat-suggestion-chip';
      btn.textContent = text;
      btn.addEventListener('click', () => {
        elInput.value = text;
        hideSuggestions();
        send();
      });
      wrap.appendChild(btn);
    });

    return wrap;
  }

  function buildInputRow() {
    const row = document.createElement('div');
    row.className = 'chat-input-row';

    elInput = document.createElement('textarea');
    elInput.className = 'chat-textarea';
    elInput.placeholder = 'Ask about departments, programs, faculty\u2026';
    elInput.rows = 1;
    elInput.addEventListener('input',   onInputChange);
    elInput.addEventListener('keydown', onKeydown);

    elSendBtn = document.createElement('button');
    elSendBtn.className = 'chat-send-btn';
    elSendBtn.disabled = true;
    elSendBtn.setAttribute('aria-label', 'Send');
    elSendBtn.innerHTML = `
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"
           stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
        <line x1="22" y1="2" x2="11" y2="13"/>
        <polygon points="22 2 15 22 11 13 2 9 22 2"/>
      </svg>`;
    elSendBtn.addEventListener('click', send);

    row.appendChild(elInput);
    row.appendChild(elSendBtn);
    return row;
  }

  // ── Message helpers ────────────────────────────────────────────────────────
  function appendMessage(role, text, sources) {
    const isBot = role === 'bot';

    const wrap = document.createElement('div');
    wrap.className = 'chat-msg ' + role;

    const avatar = document.createElement('div');
    avatar.className = 'chat-msg-avatar ' + role;
    avatar.textContent = isBot ? 'AI' : 'You';

    const bubble = document.createElement('div');
    bubble.className = 'chat-bubble';

    if (isBot) {
      bubble.innerHTML = renderMarkdown(text);
      if (sources && sources.length > 0) {
        bubble.appendChild(buildSources(sources));
      }
    } else {
      bubble.textContent = text;
    }

    wrap.appendChild(avatar);
    wrap.appendChild(bubble);
    elMessages.appendChild(wrap);
    scrollBottom();
  }

  function buildSources(sources) {
    const div = document.createElement('div');
    div.className = 'chat-sources';

    const label = document.createElement('div');
    label.className = 'chat-sources-label';
    label.textContent = 'Sources';
    div.appendChild(label);

    sources.forEach(src => {
      const parts = src.split(' | ');
      const title = parts[0] || src;
      const url   = parts[1] || null;

      const chip = document.createElement(url ? 'a' : 'span');
      chip.className = 'chat-source-chip';
      chip.textContent = title;
      if (url) {
        chip.href = url;
        chip.target = '_blank';
        chip.rel = 'noopener noreferrer';
      }
      div.appendChild(chip);
    });

    return div;
  }

  function showTyping() {
    const wrap = document.createElement('div');
    wrap.className = 'chat-typing';
    wrap.id = 'chat-typing-indicator';
    wrap.innerHTML = `
      <div class="chat-msg-avatar bot">AI</div>
      <div class="chat-typing-bubble">
        <div class="chat-typing-dot"></div>
        <div class="chat-typing-dot"></div>
        <div class="chat-typing-dot"></div>
      </div>`;
    elMessages.appendChild(wrap);
    scrollBottom();
  }

  function removeTyping() {
    const el = document.getElementById('chat-typing-indicator');
    if (el) el.remove();
  }

  function scrollBottom() {
    elMessages.scrollTop = elMessages.scrollHeight;
  }

  function hideSuggestions() {
    if (elSuggestions) elSuggestions.style.display = 'none';
  }

  // ── Input event handlers ───────────────────────────────────────────────────
  function onInputChange() {
    // Auto-resize textarea
    elInput.style.height = 'auto';
    elInput.style.height = Math.min(elInput.scrollHeight, 120) + 'px';
    // Enable/disable send button
    elSendBtn.disabled = elInput.value.trim() === '' || isLoading;
  }

  function onKeydown(e) {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      if (!elSendBtn.disabled) send();
    }
  }

  // ── Toggle open / close ────────────────────────────────────────────────────
  function toggle() {
    isOpen = !isOpen;
    elPanel.classList.toggle('open', isOpen);
    elFabIconChat.style.display  = isOpen ? 'none' : '';
    elFabIconClose.style.display = isOpen ? '' : 'none';
    elBadge.classList.remove('visible');

    if (isOpen) {
      if (!welcomeShown) {
        welcomeShown = true;
        setTimeout(() => appendMessage('bot', cfg.welcomeMessage, null), 180);
      }
      setTimeout(() => elInput.focus(), 300);
    }
  }

  // ── API call ───────────────────────────────────────────────────────────────
  async function send() {
    const question = elInput.value.trim();
    if (!question || isLoading) return;

    hideSuggestions();
    appendMessage('user', question);
    elInput.value = '';
    elInput.style.height = 'auto';

    isLoading = true;
    elSendBtn.disabled = true;
    elInput.disabled = true;
    showTyping();

    try {
      const res = await fetch(cfg.apiUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ question }),
      });

      removeTyping();

      if (!res.ok) {
        appendMessage('bot',
          `Sorry, the server returned an error (${res.status}). Please try again.`,
          null
        );
        return;
      }

      const data = await res.json();
      const answer  = data.answer  || 'I could not find an answer to that.';
      const sources = Array.isArray(data.sources) && data.sources.length
        ? data.sources
        : null;

      appendMessage('bot', answer, sources);

    } catch (err) {
      removeTyping();
      appendMessage('bot',
        'Unable to reach the server. Please check your connection and try again.',
        null
      );
      console.error('[ChatBot] fetch error:', err);
    } finally {
      isLoading = false;
      elInput.disabled = false;
      elSendBtn.disabled = elInput.value.trim() === '';
      elInput.focus();
    }
  }

  // ── Mount ──────────────────────────────────────────────────────────────────
  function mount() {
    document.body.appendChild(createFab());
    elPanel = createPanel();
    document.body.appendChild(elPanel);

    // Show badge nudge after 3 s if user hasn't opened yet
    setTimeout(() => {
      if (!isOpen) elBadge.classList.add('visible');
    }, 3000);
  }

  // ── Public API ─────────────────────────────────────────────────────────────
  function init(userConfig = {}) {
    cfg = { ...DEFAULT_CONFIG, ...userConfig };

    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', mount);
    } else {
      mount();
    }
  }

  return { init };

})();
