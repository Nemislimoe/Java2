<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="/WEB-INF/header.jsp" %>

<div class="page-wrap fade-in">
  <span class="label">Завдання 02</span>
  <h1>Таймер зворотнього відліку</h1>
  <div class="accent-bar"></div>

  <div class="card" style="max-width:500px;margin:0 auto">

    <%-- Форма введення часу --%>
    <span class="label">Час для відліку</span>
    <div class="form-row" style="margin-bottom:.5rem">
      <div>
        <span class="label">Години</span>
        <input type="number" id="inpH" min="0" max="23" value="0" placeholder="0">
      </div>
      <div>
        <span class="label">Хвилини</span>
        <input type="number" id="inpM" min="0" max="59" value="1" placeholder="1">
      </div>
    </div>
    <div class="form-row" style="margin-bottom:1.2rem">
      <div>
        <span class="label">Секунди</span>
        <input type="number" id="inpS" min="0" max="59" value="30" placeholder="30">
      </div>
      <div></div>
    </div>

    <div style="display:flex;gap:.8rem;justify-content:center;margin-bottom:1.5rem">
      <button class="btn" onclick="startTimer()">▶ Старт</button>
      <button class="btn secondary" onclick="pauseTimer()">⏸ Пауза</button>
      <button class="btn secondary" onclick="resetTimer()">↺ Скинути</button>
    </div>

    <%-- Дисплей таймера --%>
    <div class="timer-ring">
      <svg width="200" height="200" viewBox="0 0 200 200">
        <circle cx="100" cy="100" r="88" fill="none" stroke="var(--border)" stroke-width="8"/>
        <circle id="progressRing" cx="100" cy="100" r="88" fill="none"
                stroke="var(--accent)" stroke-width="8"
                stroke-dasharray="553" stroke-dashoffset="0"
                stroke-linecap="round"
                transform="rotate(-90 100 100)"
                style="transition:stroke-dashoffset .9s linear"/>
        <text id="timerText" x="100" y="108"
              font-family="'JetBrains Mono',monospace"
              font-size="36" fill="#e8c547"
              text-anchor="middle">00:00</text>
      </svg>
    </div>

    <div id="statusMsg" style="text-align:center;font-family:var(--mono);font-size:.8rem;color:var(--muted);min-height:1.2rem"></div>
  </div>
</div>

<script>
let total = 0, remaining = 0, interval = null, running = false;
const ring = document.getElementById('progressRing');
const CIRC = 553;

function pad(n){ return String(n).padStart(2,'0'); }

function fmt(sec){
  const h = Math.floor(sec/3600);
  const m = Math.floor((sec%3600)/60);
  const s = sec%60;
  return h > 0
    ? pad(h)+':'+pad(m)+':'+pad(s)
    : pad(m)+':'+pad(s);
}

function updateDisplay(){
  document.getElementById('timerText').textContent = fmt(remaining);
  const pct = total > 0 ? (remaining / total) : 1;
  ring.setAttribute('stroke-dashoffset', CIRC * (1 - pct));
  ring.setAttribute('stroke', remaining <= 10 && remaining > 0 ? '#e05c5c' : '#e8c547');
  document.getElementById('timerText').setAttribute('fill', remaining <= 10 && remaining > 0 ? '#e05c5c' : '#e8c547');
}

function startTimer(){
  if (running) return;
  if (remaining === 0){
    const h = parseInt(document.getElementById('inpH').value)||0;
    const m = parseInt(document.getElementById('inpM').value)||0;
    const s = parseInt(document.getElementById('inpS').value)||0;
    total = h*3600 + m*60 + s;
    remaining = total;
    if (total <= 0){ setStatus('⚠ Введіть час більше нуля'); return; }
  }
  running = true;
  setStatus('⏱ Відлік...');
  interval = setInterval(()=>{
    if (remaining <= 0){
      clearInterval(interval); running = false;
      setStatus('✅ Час вийшов!');
      ring.setAttribute('stroke','var(--green)');
      return;
    }
    remaining--;
    updateDisplay();
  }, 1000);
  updateDisplay();
}

function pauseTimer(){
  if (!running) return;
  clearInterval(interval); running = false;
  setStatus('⏸ Пауза');
}

function resetTimer(){
  clearInterval(interval); running = false;
  remaining = 0; total = 0;
  document.getElementById('timerText').textContent = '00:00';
  ring.setAttribute('stroke-dashoffset','0');
  ring.setAttribute('stroke','var(--accent)');
  document.getElementById('timerText').setAttribute('fill','#e8c547');
  setStatus('');
}

function setStatus(msg){ document.getElementById('statusMsg').textContent = msg; }
</script>
</body></html>
