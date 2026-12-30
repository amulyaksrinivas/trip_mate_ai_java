const API = '/api';
const state = { user: null, destinations: [], page: 'home', category: 'All', plannerResult: null, selectedDestination: null, authMode: 'login' };
const homeView = document.querySelector('#homeView');
const appView = document.querySelector('#appView');
const authModal = document.querySelector('#authModal');
const toast = document.querySelector('#toast');
const money = value => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(Number(value || 0));
const escapeHtml = value => String(value ?? '').replace(/[&<>"']/g, char => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[char]);

async function api(path, options = {}) {
  const response = await fetch(API + path, {
    credentials: 'same-origin',
    ...options,
    headers: { ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...(options.headers || {}) }
  });
  const payload = response.status === 204 ? null : await response.json().catch(() => ({}));
  if (!response.ok) {
    const error = new Error(payload.error || payload.message || (response.status === 401 ? 'Please sign in to continue.' : 'Something went wrong. Please try again.'));
    error.status = response.status;
    throw error;
  }
  return payload;
}
function toastMessage(message) {
  toast.textContent = message;
  toast.classList.add('show');
  clearTimeout(toastMessage.timer);
  toastMessage.timer = setTimeout(() => toast.classList.remove('show'), 3200);
}
function imageFor(place) { return escapeHtml(place.imageUrl || 'https://images.unsplash.com/photo-1470770841072-f978cf4d019e?auto=format&fit=crop&w=900&q=80'); }
function destinationCard(place) {
    const inWishlist = state.page === 'wishlist';
  return `<article class="destination-card" data-detail="${place.id}" tabindex="0" aria-label="Explore ${escapeHtml(place.name)}">
    <img src="${imageFor(place)}" alt="${escapeHtml(place.name)}, ${escapeHtml(place.region)}" loading="lazy">
    <span class="card-price">from ${money(place.estimatedCost)}</span>
    <button class="card-save" data-action="save-destination" data-id="${place.id}" aria-label="${inWishlist ? 'Remove' : 'Save'} ${escapeHtml(place.name)}" title="${inWishlist ? 'Remove from wishlist' : 'Add to wishlist'}">${inWishlist ? '×' : '♡'}</button>
    <div class="destination-card-copy"><span class="card-category">${escapeHtml(place.category)}${place.hiddenGem ? ' · hidden gem' : ''}</span><h3>${escapeHtml(place.name)}</h3><p>${escapeHtml(place.region)} &nbsp; · &nbsp; ★ ${Number(place.rating).toFixed(1)}</p></div>
  </article>`;
}
function pageHeading(eyebrow, title, subtitle, actions = '') {
  return `<div class="app-page-heading"><div><div class="eyebrow">${eyebrow}</div><h1>${title}</h1><p>${subtitle}</p></div><div class="heading-actions">${actions}</div></div>`;
}
function signInPrompt(message) {
  return `<div class="result-panel"><div class="result-header"><div><h3>Keep your plans close.</h3><p>${escapeHtml(message)}</p></div><button class="button button-green" data-action="open-login">Sign in <span>↗</span></button></div></div>`;
}
async function loadDestinations() {
  try { state.destinations = await api('/destinations'); }
  catch (error) { toastMessage(error.message); state.destinations = []; }
  return state.destinations;
}
function syncUrlForPage(page, options = {}) {
  if (options.fromPopState) return;
  const targetPath = page === 'home' ? '/' : '/' + page;
  if (location.pathname !== targetPath) {
    if (options.replace) history.replaceState({ page }, '', targetPath);
    else history.pushState({ page }, '', targetPath);
  }
}
function setPage(page, options = {}) {
  state.page = page;
  if (page === 'login') { openAuth('login', options); return; }
  if (page === 'register') { openAuth('register', options); return; }
  if (page === 'admin/login') { openAuth('admin-login', options); return; }
  if (authModal.classList.contains('open')) closeAuth(true);
  if (['home', 'explore', 'stays', 'planner', 'trips', 'bookings', 'wishlist', 'profile', 'budget', 'assistant', 'attractions', 'checklist', 'user/dashboard', 'admin/dashboard', 'admin/users', 'admin/destinations', 'admin/attractions', 'admin/stays', 'admin/trips', 'admin/reviews'].includes(page)) {
    syncUrlForPage(page, options);
  }
  document.querySelectorAll('.nav-link').forEach(link => link.classList.toggle('active', link.dataset.page === page));
  document.querySelector('.main-nav').classList.remove('open');
  if (page === 'home') {
    homeView.hidden = false;
    appView.hidden = true;
    window.scrollTo({ top: 0, behavior: 'smooth' });
    return;
  }
  homeView.hidden = true;
  appView.hidden = false;
  window.scrollTo({ top: 0, behavior: 'smooth' });
  if (page === 'admin/dashboard') return renderAdminDashboard();
  if (page === 'admin/users') return renderAdminUsers();
  if (page === 'admin/destinations') return renderAdminDestinations();
  if (page === 'admin/attractions') return renderAdminAttractions();
  if (page === 'admin/stays') return renderAdminStays();
  if (page === 'admin/trips') return renderAdminTrips();
  if (page === 'admin/reviews') return renderAdminReviews();
  if (page === 'user/dashboard') return renderUserDashboard();
  renderPage(page);
}
async function renderPage(page) {
  appView.innerHTML = '<div class="loading-line">Putting the details together...</div>';
  if (['explore', 'stays', 'planner', 'attractions', 'checklist', 'dashboard'].includes(page) && !state.destinations.length) await loadDestinations();
  if (page === 'explore') return renderExplore();
  if (page === 'stays') return renderStays();
  if (page === 'bookings') return renderBookings();
  if (page === 'planner') return renderPlanner();
  if (page === 'budget') return renderBudget();
  if (page === 'assistant') return renderAssistant();
  if (page === 'attractions') return renderAttractions();
  if (page === 'trips') return renderTrips();
  if (page === 'wishlist') return renderWishlist();
  if (page === 'profile') return renderProfile();
  if (page === 'checklist') return renderChecklist();
  if (page === 'dashboard') return renderDashboard();
}

function renderExplore() {
  const categories = ['All', 'Beaches', 'Mountains', 'Historical', 'Adventure', 'Nature', 'Wildlife', 'Religious', 'Family', 'Romantic', 'Culture'];
  appView.innerHTML = `${pageHeading('FIND YOUR KIND OF ELSEWHERE', 'Places that <em>stay with you.</em>', 'Considered escapes across India, matched to your pace and your pocket.', '<button class="button button-green" data-page="planner">Plan a trip <span>↗</span></button>')}
    <div class="explore-tools"><input class="control-input" id="exploreSearch" placeholder="Search a place or region" aria-label="Search places"><select class="control-select" id="budgetFilter" aria-label="Maximum estimated trip price"><option value="">Any budget</option><option value="6000">Under ₹6,000</option><option value="8000">Under ₹8,000</option><option value="10000">Under ₹10,000</option></select><label class="filter-chip"><input type="checkbox" id="hiddenFilter"> Hidden gems</label></div>
    <div class="filter-bar">${categories.map(category => `<button class="filter-chip ${state.category === category ? 'active' : ''}" data-category="${category}">${category}</button>`).join('')}</div>
    <div class="app-destination-grid" id="exploreGrid"></div>
    <section class="compare-panel result-panel"><div class="result-header"><div><h3>Two good options. One clear choice.</h3><p>Compare estimated cost and destination style side by side.</p></div></div><div class="explore-tools"><select class="control-select" id="compareLeft" aria-label="First destination"></select><select class="control-select" id="compareRight" aria-label="Second destination"></select><button class="button button-dark" id="compareButton">Compare <span>↗</span></button></div><div id="compareResult"></div></section>`;
  populateCompare();
  refreshExplore();
  appView.querySelectorAll('[data-category]').forEach(button => button.addEventListener('click', () => {
    state.category = button.dataset.category;
    appView.querySelectorAll('[data-category]').forEach(item => item.classList.toggle('active', item === button));
    refreshExplore();
  }));
  ['exploreSearch', 'budgetFilter', 'hiddenFilter'].forEach(id => document.getElementById(id).addEventListener('input', refreshExplore));
  document.getElementById('compareButton').addEventListener('click', comparePlaces);
}
function refreshExplore() {
  const search = document.getElementById('exploreSearch')?.value || '';
  const budget = document.getElementById('budgetFilter')?.value || '';
  const hidden = document.getElementById('hiddenFilter')?.checked;
  const params = new URLSearchParams();
  if (search) params.set('q', search);
  if (state.category !== 'All') params.set('category', state.category);
  if (budget) params.set('budget', budget);
  if (hidden) params.set('hidden', 'true');
  api('/destinations?' + params.toString()).then(places => {
    const grid = document.getElementById('exploreGrid');
    if (!grid) return;
    grid.innerHTML = places.length ? places.map(destinationCard).join('') : '<div class="empty-state">No places match those filters yet. Try a wider search.</div>';
  }).catch(error => toastMessage(error.message));
}
function populateCompare() {
  ['compareLeft', 'compareRight'].forEach((id, index) => {
    const select = document.getElementById(id);
    select.innerHTML = state.destinations.map((place, placeIndex) => `<option value="${place.id}" ${placeIndex === index ? 'selected' : ''}>${escapeHtml(place.name)} · ${money(place.estimatedCost)}</option>`).join('');
  });
}
async function comparePlaces() {
  try {
    const left = document.getElementById('compareLeft').value;
    const right = document.getElementById('compareRight').value;
    const result = await api(`/compare?left=${left}&right=${right}`);
    const [a, b] = result.destinations;
    document.getElementById('compareResult').innerHTML = `<div class="stat-row"><div class="stat-box"><span>${escapeHtml(a.name)} · ${escapeHtml(a.category)}</span><strong>${money(a.estimatedCost)}</strong></div><div class="stat-box"><span>${escapeHtml(b.name)} · ${escapeHtml(b.category)}</span><strong>${money(b.estimatedCost)}</strong></div><div class="stat-box"><span>Lower estimated cost</span><strong>${escapeHtml(result.comparison.lowerCost)}</strong></div></div>`;
  } catch (error) { toastMessage(error.message); }
}
function destinationOptions(selected) {
  return state.destinations.map(place => `<option value="${escapeHtml(place.name)}" ${selected === place.name ? 'selected' : ''}>${escapeHtml(place.name)} · ${escapeHtml(place.region)}</option>`).join('');
}
function renderPlanner() {
  const editing = state.tripToEdit;
  const defaultPlace = editing?.destination || state.destinations[0]?.name || '';
  appView.innerHTML = `${pageHeading('A PLAN THAT FEELS LIKE YOURS', editing ? 'Make it <em>your own.</em>' : 'Let the good part <em>begin.</em>', editing ? 'Adjust the details and rebuild your saved itinerary.' : 'A flexible day-by-day itinerary, with a budget that adds up.')}
    <div class="page-layout"><div class="main-column"><form class="form-panel" id="plannerForm"><h2>What are you dreaming up?</h2><p>Change any detail later. This is a first draft, not a fixed schedule.</p><div class="form-grid">
      <label class="form-label">Destination<select class="control-input" name="destination" required><option value="">Choose a destination</option>${destinationOptions(defaultPlace)}</select></label>
      <label class="form-label">Starting date<input class="control-input" name="startDate" type="date" min="${new Date().toISOString().slice(0,10)}" value="${editing?.startDate || new Date(Date.now()+14*86400000).toISOString().slice(0,10)}" required></label>
      <label class="form-label">How many days?<input class="control-input" name="days" type="number" min="1" max="30" value="${editing?.days || 3}" required></label>
      <label class="form-label">Travelers<input class="control-input" name="travelers" type="number" min="1" max="20" value="${editing?.travelers || 2}" required></label>
      <label class="form-label">Total group budget (₹)<input class="control-input" name="budget" type="number" min="0" step="500" value="${editing?.budget || 20000}" required></label>
      <label class="form-label">What matters most?<select class="control-input" name="preferences"><option>Slow mornings & local food</option><option>Nature and scenic walks</option><option>History and culture</option><option>Adventure and outdoors</option><option>Family-friendly activities</option><option>Romantic moments</option></select></label>
    </div><div class="form-actions"><button class="button button-green" type="submit">Build my itinerary <span>✳</span></button><span class="form-hint">Plans are estimates; your trip is yours.</span></div></form><div id="plannerResult"></div></div>
    <aside class="side-panel"><div class="eyebrow">A GOOD PLACE TO START</div><h3>Small details make better trips.</h3><p>Leave room for a long lunch, a detour, or the place someone local insists you see.</p><button class="text-link" data-page="assistant">Ask the travel assistant <span>↗</span></button><hr><div class="eyebrow">BEFORE YOU GO</div><p>Get a destination-specific packing checklist when your plan comes together.</p><button class="text-link" data-page="checklist">Open checklist <span>↗</span></button></aside></div>`;
  if (editing) {
    state.editTripId = editing.id;
    state.plannerRequest = { destination: editing.destination, days: editing.days, travelers: editing.travelers, budget: editing.budget, startDate: editing.startDate || null, preferences: '' };
    const button = appView.querySelector('#plannerForm button[type="submit"]');
    button.innerHTML = 'Update itinerary <span>↗</span>';
  } else state.editTripId = null;
  document.getElementById('plannerForm').addEventListener('submit', generatePlan);
}
async function generatePlan(event) {
  event.preventDefault();
  const form = event.currentTarget;
  if (!form.reportValidity()) return;
  const data = Object.fromEntries(new FormData(form));
  const request = { ...data, days: Number(data.days), travelers: Number(data.travelers), budget: Number(data.budget) };
  const resultPanel = document.getElementById('plannerResult');
  resultPanel.innerHTML = '<div class="loading-line">Finding a good rhythm for your days...</div>';
  try {
    state.plannerResult = await api('/plan', { method: 'POST', body: JSON.stringify(request) });
    state.plannerRequest = request;
    renderPlanResult(state.plannerResult, resultPanel, true);
  } catch (error) { resultPanel.innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
}
function renderPlanResult(plan, host, allowSave) {
  const breakdown = Object.entries(plan.breakdown || {});
  host.innerHTML = `<section class="result-panel"><div class="result-header"><div><div class="eyebrow">YOUR FIRST DRAFT</div><h3>${escapeHtml(plan.days)} days in ${escapeHtml(plan.destination)}</h3><p>${escapeHtml(plan.travelers)} traveler${plan.travelers === 1 ? '' : 's'} · ${plan.fitsBudget ? 'Within budget' : 'Over budget'} by ${money(Math.abs(plan.remaining))}</p></div><div class="result-number">${money(plan.estimatedTotal)}<small>estimated group total</small></div></div>
    <div class="stat-row"><div class="stat-box"><span>Per person</span><strong>${money(plan.perPerson)}</strong></div><div class="stat-box"><span>Your budget</span><strong>${money(plan.budget)}</strong></div><div class="stat-box"><span>${plan.remaining >= 0 ? 'Left to spend' : 'Over budget'}</span><strong>${money(Math.abs(plan.remaining))}</strong></div></div>
    <div class="budget-lines">${breakdown.map(([name, value]) => `<div class="budget-line"><span>${escapeHtml(name)}</span><div class="budget-track"><div class="budget-fill" style="width:${Math.min(100, Math.round(value / Math.max(1, plan.estimatedTotal) * 100))}%"></div></div><strong>${money(value)}</strong></div>`).join('')}</div>
    <div class="itinerary-list">${(plan.itinerary || []).map(day => `<article class="itinerary-day"><div class="day-heading"><strong>Day ${day.day}</strong><span>${escapeHtml(day.date)} · ${money(day.dailyCost)} est.</span></div><div class="activity-grid"><div><small>MORNING</small><strong>${escapeHtml(day.morning)}</strong></div><div><small>AFTERNOON</small><strong>${escapeHtml(day.afternoon)}</strong></div><div><small>EVENING</small><strong>${escapeHtml(day.evening)}</strong></div></div><div class="itinerary-extra"><span>🍽 ${escapeHtml(day.food)}</span><span>${escapeHtml(day.travelTip)}</span></div></article>`).join('')}</div>
    <div class="form-actions">${allowSave ? `<button class="button button-dark" data-action="${state.editTripId ? 'update-trip' : 'save-trip'}">${state.editTripId ? 'Update saved trip' : 'Save this trip'} <span>${state.editTripId ? '↗' : '♡'}</span></button>` : ''}<button class="small-action" data-action="copy-plan">Share plan ↗</button><button class="small-action" data-page="checklist">Make a packing list</button></div><p class="form-hint">${escapeHtml(plan.note || '')}</p></section>`;
}
function renderBudget() {
  appView.innerHTML = `${pageHeading('THE NUMBERS, WITHOUT THE GUESSWORK', 'A budget with <em>breathing room.</em>', 'See where your travel money goes, before you go.')}
    <div class="page-layout"><div class="main-column"><form class="form-panel" id="budgetForm"><h2>Estimate the whole trip</h2><p>Use your best guess. You can adjust the inputs as plans get clearer.</p><div class="form-grid">
      <label class="form-label">Trip length · days<input class="control-input" type="number" name="days" min="1" max="60" value="3" required></label><label class="form-label">Number of travelers<input class="control-input" type="number" name="travelers" min="1" max="20" value="2" required></label>
      <label class="form-label">Daily food & activities · per person (₹)<input class="control-input" type="number" name="dailySpend" min="0" value="1600" required></label><label class="form-label">Getting there · per person (₹)<input class="control-input" type="number" name="transport" min="0" value="2400" required></label>
      <label class="form-label">Stay · per person / night (₹)<input class="control-input" type="number" name="accommodation" min="0" value="1800" required></label><label class="form-label">Your total group budget (₹)<input class="control-input" type="number" name="budget" min="0" value="25000" required></label>
    </div><div class="form-actions"><button class="button button-green" type="submit">Estimate expenses <span>↗</span></button></div></form><div id="budgetResult"></div></div><aside class="side-panel"><div class="eyebrow">A SMALL MONEY-SAVER</div><h3>Travel lighter on the wallet.</h3><p>Stay just outside the busiest area, take the early train, and let one local meal become the highlight of your day.</p><button class="text-link" data-page="explore">Find budget-friendly places <span>↗</span></button></aside></div>`;
  document.getElementById('budgetForm').addEventListener('submit', calculateBudget);
}
async function calculateBudget(event) {
  event.preventDefault();
  const form = event.currentTarget;
  if (!form.reportValidity()) return;
  const raw = Object.fromEntries(new FormData(form));
  const request = Object.fromEntries(Object.entries(raw).map(([key, value]) => [key, Number(value)]));
  try {
    const result = await api('/budget', { method: 'POST', body: JSON.stringify(request) });
    const breakdown = Object.entries(result.breakdown);
    document.getElementById('budgetResult').innerHTML = `<div class="result-panel"><div class="result-header"><div><div class="eyebrow">YOUR ESTIMATE</div><h3>${result.fitsBudget ? 'Looking good.' : 'A little over your number.'}</h3><p>${result.fitsBudget ? 'There is room in your budget for the unexpected.' : 'Try fewer nights or a different stay to bring this closer.'}</p></div><div class="result-number">${money(result.total)}<small>estimated total</small></div></div><div class="stat-row"><div class="stat-box"><span>Each traveler</span><strong>${money(result.perPerson)}</strong></div><div class="stat-box"><span>Budget remaining</span><strong>${money(result.remaining)}</strong></div><div class="stat-box"><span>Group size</span><strong>${request.travelers}</strong></div></div><div class="budget-lines">${breakdown.map(([name, amount]) => `<div class="budget-line"><span>${escapeHtml(name)}</span><div class="budget-track"><div class="budget-fill" style="width:${Math.min(100, Math.round(amount/result.total*100))}%"></div></div><strong>${money(amount)}</strong></div>`).join('')}</div><p class="form-hint" style="margin-top:15px">Estimate scales with group size and trip duration. Actual prices vary.</p></div>`;
  } catch (error) { toastMessage(error.message); }
}
function renderAssistant() {
  appView.innerHTML = `${pageHeading('A GOOD QUESTION GOES A LONG WAY', 'Ask away. <em>We’re listening.</em>', 'A practical travel companion, ready when your group chat gets stuck.')}
    <div class="page-layout"><div class="main-column"><section class="chat-window"><div class="chat-head"><div class="chat-avatar">t</div><div><strong>TripMate assistant</strong><small>Here with ideas, not reservations</small></div></div><div class="chat-messages" id="chatMessages"><div class="chat-bubble">Hi, I’m your TripMate travel guide. Share a place, a budget, or a half-formed idea and we’ll start there.</div></div><div class="chat-suggestions"><button data-prompt="Suggest a trip under ₹5,000">Under ₹5,000</button><button data-prompt="Best places to visit in Karnataka?">Karnataka ideas</button><button data-prompt="What should I pack for a mountain trip?">Mountain packing</button></div><form class="chat-form" id="chatForm"><input name="message" placeholder="Ask about a place, budget, or trip..." required maxlength="500" autocomplete="off"><button class="button button-green" type="submit" aria-label="Send message">Send ↗</button></form></section></div><aside class="side-panel"><div class="eyebrow">GOOD TO KNOW</div><h3>Useful, even without a signal.</h3><p>The assistant uses a local travel guide when no AI key is configured. Add a provider integration later for live, conversational recommendations.</p><button class="text-link" data-page="planner">Turn an idea into a plan <span>↗</span></button></aside></div>`;
  document.getElementById('chatForm').addEventListener('submit', sendChat);
  appView.querySelectorAll('[data-prompt]').forEach(button => button.addEventListener('click', () => sendChatText(button.dataset.prompt)));
}
async function sendChat(event) { event.preventDefault(); const form = event.currentTarget; const input = form.elements.message; const message = input.value.trim(); if (message) { input.value = ''; await sendChatText(message); } }
async function sendChatText(message) {
  const messages = document.getElementById('chatMessages');
  if (!messages) return;
  messages.insertAdjacentHTML('beforeend', `<div class="chat-bubble user">${escapeHtml(message)}</div><div class="chat-bubble" data-pending>Thinking through it...</div>`);
  messages.scrollTop = messages.scrollHeight;
  try {
    const result = await api('/chat', { method: 'POST', body: JSON.stringify({ message }) });
    messages.querySelector('[data-pending]')?.remove();
    messages.insertAdjacentHTML('beforeend', `<div class="chat-bubble">${escapeHtml(result.answer)}<small>${escapeHtml(result.source)}</small></div>`);
  } catch (error) { messages.querySelector('[data-pending]')?.remove(); messages.insertAdjacentHTML('beforeend', `<div class="chat-bubble">${escapeHtml(error.message)}</div>`); }
  messages.scrollTop = messages.scrollHeight;
}
function renderAttractions() {
  const place = state.selectedDestination || state.destinations[0];
  appView.innerHTML = `${pageHeading('A LITTLE CLOSER TO THE GOOD STUFF', 'The places around <em>the place.</em>', 'Local landmarks, with the useful details close at hand.', `<button class="button button-dark" data-page="explore">Choose another place <span>⌄</span></button>`)}
    <div class="form-panel"><div class="explore-tools"><select class="control-input" id="attractionDestination">${state.destinations.map(item => `<option value="${item.id}" ${place && place.id === item.id ? 'selected' : ''}>${escapeHtml(item.name)} · ${escapeHtml(item.region)}</option>`).join('')}</select></div><div class="attraction-list" id="attractionList"><div class="loading-line">Finding nearby places...</div></div></div><div class="form-actions"><button class="small-action" id="weatherButton">Check weather availability</button><span id="weatherMessage" class="form-hint"></span></div>`;
  document.getElementById('attractionDestination').addEventListener('change', event => { state.selectedDestination = state.destinations.find(item => item.id === Number(event.target.value)); loadAttractions(event.target.value); });
  document.getElementById('weatherButton').addEventListener('click', showWeather);
  if (place) loadAttractions(place.id);
}
async function loadAttractions(id) {
  const list = document.getElementById('attractionList');
  if (!list) return;
  list.innerHTML = '<div class="loading-line">Finding nearby places...</div>';
  try {
    const items = await api(`/destinations/${id}/attractions`);
    list.innerHTML = items.map((item, index) => `<article class="attraction-item"><div class="attraction-thumb">${['⌖','✳','◉','⌂'][index%4]}</div><div><h3>${escapeHtml(item.name)}</h3><p>${escapeHtml(item.description)}</p><div class="attraction-meta"><span>${escapeHtml(item.distance)} away</span><span>${money(item.entryFee)} entry</span><span>${escapeHtml(item.duration)}</span></div></div><a class="small-action" href="${escapeHtml(item.mapUrl)}" target="_blank" rel="noreferrer">Open map ↗</a></article>`).join('');
  } catch (error) { list.innerHTML = `<p>${escapeHtml(error.message)}</p>`; }
}
async function showWeather() {
  const place = state.selectedDestination || state.destinations[0];
  if (!place) return;
  try { const result = await api(`/weather?destination=${encodeURIComponent(place.name)}`); document.getElementById('weatherMessage').textContent = result.message; }
  catch (error) { toastMessage(error.message); }
}
async function renderTrips() {
  appView.innerHTML = `${pageHeading('YOUR TRAVEL, IN ONE PLACE', 'Plans worth <em>keeping.</em>', 'Pick up where you left off, or start somewhere new.', '<button class="button button-green" data-page="planner">Plan a trip <span>↗</span></button>')}<div id="tripContent"><div class="loading-line">Loading your trips...</div></div>`;
  try {
    const items = await api('/trips');
    document.getElementById('tripContent').innerHTML = items.length ? `<div class="trip-list">${items.map(trip => `<article class="trip-item"><div><h3>${escapeHtml(trip.destination)}</h3><p>${trip.days} days · ${trip.travelers} travelers · est. ${money(trip.estimatedCost)}${trip.startDate ? ' · starts ' + escapeHtml(trip.startDate) : ''}</p></div><div class="trip-item-actions"><button class="small-action" data-action="edit-trip" data-id="${trip.id}" data-destination="${escapeHtml(trip.destination)}" data-days="${trip.days}" data-travelers="${trip.travelers}" data-budget="${trip.budget}" data-start-date="${trip.startDate || ''}">Edit</button><button class="small-action" data-action="share-trip" data-code="${escapeHtml(trip.shareCode)}">Share ↗</button><button class="small-action danger" data-action="delete-trip" data-id="${trip.id}">Delete</button></div></article>`).join('')}</div>` : `<div class="empty-state">No saved trips yet. Your next good idea can start here.</div><button class="button button-green" data-page="planner">Plan your first trip <span>↗</span></button>`;
  } catch (error) { document.getElementById('tripContent').innerHTML = error.status === 401 ? signInPrompt('Sign in to see your saved itineraries and share a plan with your crew.') : `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
}
async function renderWishlist() {
  appView.innerHTML = `${pageHeading('PLACES TO COME BACK TO', 'A list of <em>maybe someday.</em>', 'Keep the places that caught your eye within easy reach.', '<button class="button button-green" data-page="explore">Find a place <span>↗</span></button>')}<div id="wishlistContent"><div class="loading-line">Opening your wishlist...</div></div>`;
  try {
    const items = await api('/wishlist');
    document.getElementById('wishlistContent').innerHTML = items.length ? `<div class="app-destination-grid">${items.map(destinationCard).join('')}</div>` : '<div class="empty-state">Your wishlist is ready for its first place. Browse destinations and tap the heart to save one.</div>';
  } catch (error) { document.getElementById('wishlistContent').innerHTML = error.status === 401 ? signInPrompt('Sign in to save the places you want to return to.') : `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
}
async function renderProfile() {
  if (!state.user) {
    try { const me = await api('/auth/me'); if (me.authenticated) state.user = me; } catch { /* profile remains signed out */ }
  }
  if (!state.user) {
    appView.innerHTML = `${pageHeading('YOUR TRIPMATE ACCOUNT', 'Make room for <em>more journeys.</em>', 'Save plans, build a wishlist, and keep your travel details together.')}${signInPrompt('Create a free account or sign in to manage your profile.')}`;
    return;
  }
  appView.innerHTML = `${pageHeading('YOUR TRIPMATE ACCOUNT', 'A little space <em>for you.</em>', 'Update your details and keep your password secure.')}
    <div class="form-panel profile-panel"><div class="eyebrow">ACCOUNT DETAILS</div><h2>${escapeHtml(state.user.name)}</h2><p>${escapeHtml(state.user.email)} · ${escapeHtml(state.user.role.replace('ROLE_', ''))}</p><form id="profileForm"><label class="form-label">Your name<input class="control-input" name="name" value="${escapeHtml(state.user.name)}" required minlength="2" maxlength="100"></label><div class="form-actions"><button class="button button-green" type="submit">Save name <span>↗</span></button><button class="small-action" type="button" data-action="logout">Sign out</button></div></form><hr><form id="passwordForm" class="form-grid" style="margin-top:18px"><label class="form-label">Current password<input class="control-input" name="currentPassword" type="password" minlength="8" required></label><label class="form-label">New password<input class="control-input" name="newPassword" type="password" minlength="8" required></label><label class="form-label full-width">Confirm new password<input class="control-input" name="confirmPassword" type="password" minlength="8" required></label><div class="form-actions full-width"><button class="button button-dark" type="submit">Change password</button></div></form></div>`;
  document.getElementById('profileForm').addEventListener('submit', updateProfile);
  document.getElementById('passwordForm').addEventListener('submit', changePassword);
}
async function updateProfile(event) {
  event.preventDefault();
  const name = new FormData(event.currentTarget).get('name').trim();
  try { state.user = await api('/auth/profile', { method: 'PATCH', body: JSON.stringify({ name }) }); toastMessage('Profile updated.'); renderProfile(); }
  catch (error) { toastMessage(error.message); }
}
async function changePassword(event) {
  event.preventDefault();
  const body = Object.fromEntries(new FormData(event.currentTarget));
  if (body.newPassword !== body.confirmPassword) { toastMessage('Password mismatch.'); return; }
  try { const result = await api('/auth/password', {method:'POST', body:JSON.stringify(body)}); toastMessage(result.message); event.currentTarget.reset(); }
  catch (error) { toastMessage(error.message); }
}
async function renderChecklist() {
  const place = state.selectedDestination || state.destinations[0];
  const category = place?.category || 'general';
  appView.innerHTML = `${pageHeading('THE LAST LITTLE DETAILS', 'Ready for <em>the road.</em>', 'A practical list for the things you will be glad you packed.', `<button class="button button-dark" data-page="planner">Back to your plan <span>↗</span></button>`)}<div class="page-layout"><div class="main-column"><div class="form-panel"><label class="form-label">Trip style<select class="control-input" id="checklistCategory"><option ${category.toLowerCase().includes('mountain')?'selected':''}>Mountains</option><option ${category.toLowerCase().includes('beach')?'selected':''}>Beaches</option><option>City break</option><option>General</option></select></label><div id="checklistItems" class="checklist" style="margin-top:17px"></div></div></div><aside class="side-panel"><div class="eyebrow">ONE MORE THING</div><h3>Keep a little space for the unexpected.</h3><p>A photo of your ID, offline maps, and a flexible first day can make a big difference.</p></aside></div>`;
  document.getElementById('checklistCategory').addEventListener('change', event => loadChecklist(event.target.value));
  loadChecklist(document.getElementById('checklistCategory').value);
}
async function loadChecklist(category) {
  try {
    const result = await api(`/checklist/${encodeURIComponent(category)}`);
    const list = document.getElementById('checklistItems');
    if (!list) return;
    list.innerHTML = result.items.map((item, index) => `<label class="checklist-item"><input type="checkbox" data-check="${index}"><span>${escapeHtml(item)}</span></label>`).join('');
    list.querySelectorAll('input').forEach(input => input.addEventListener('change', () => input.closest('.checklist-item').classList.toggle('checked', input.checked)));
  } catch (error) { toastMessage(error.message); }
}
async function renderDashboard() {
  let me = state.user;
  if (!me) { try { const response = await api('/auth/me'); if (response.authenticated) state.user = me = response; } catch { /* signed out */ } }
  if (!state.destinations.length) await loadDestinations();
  if (!me) {
    appView.innerHTML = `${pageHeading('A FRESH PAGE, A NEW PLACE', 'Your next journey starts <em>here.</em>', 'Sign in to make this space yours, or start exploring right away.')}${signInPrompt('Your dashboard keeps saved trips, wishes, and planning shortcuts together.')}<section class="section-block" style="padding-top:35px"><div class="section-heading"><div><div class="eyebrow">A FEW IDEAS TO GET YOU GOING</div><h2>Good places to <em>begin.</em></h2></div></div><div class="app-destination-grid">${state.destinations.slice(0,3).map(destinationCard).join('')}</div></section>`;
    return;
  }
  let trips = [], wishlist = [];
  try { trips = await api('/trips'); } catch { /* dashboard still renders */ }
  try { wishlist = await api('/wishlist'); } catch { /* dashboard still renders */ }
  appView.innerHTML = `${pageHeading('YOUR TRAVEL DESK', `Good to see you, <em>${escapeHtml(me.name.split(' ')[0])}.</em>`, 'Your next idea is closer than you think.', '<button class="button button-green" data-page="planner">Plan a new trip <span>↗</span></button>')}<div class="stat-row"><div class="stat-box"><span>Saved trips</span><strong>${trips.length}</strong></div><div class="stat-box"><span>Wishlist places</span><strong>${wishlist.length}</strong></div><div class="stat-box"><span>Travel guide</span><strong>Ready</strong></div></div><div class="page-layout"><section><div class="section-heading"><div><div class="eyebrow">PICK UP WHERE YOU LEFT OFF</div><h2 style="font-size:29px">Your <em style="color:var(--coral)">upcoming trips.</em></h2></div><button class="text-link" data-page="trips">All trips ↗</button></div>${trips.length ? `<div class="trip-list">${trips.slice(0,3).map(trip => `<article class="trip-item"><div><h3>${escapeHtml(trip.destination)}</h3><p>${trip.days} days · ${money(trip.estimatedCost)} estimated</p></div><button class="small-action" data-action="share-trip" data-code="${escapeHtml(trip.shareCode)}">Share ↗</button></article>`).join('')}</div>` : '<p class="form-hint">Your saved trip plans will find a home here.</p>'}</section><aside class="side-panel"><div class="eyebrow">BUDGET SNAPSHOT</div><h3>Keep the number in view.</h3><p>Sketch out transport, stay, and daily spending before booking.</p><button class="text-link" data-page="budget">Open budget estimator ↗</button></aside></div><section class="section-block" style="padding-top:60px"><div class="section-heading"><div><div class="eyebrow">A FEW PLACES TO CONSIDER</div><h2>Somewhere <em style="color:var(--coral)">good.</em></h2></div><button class="text-link" data-page="explore">Explore all ↗</button></div><div class="app-destination-grid">${state.destinations.slice(0,3).map(destinationCard).join('')}</div></section>`;
}

function openAuth(mode = 'login', options = {}) {
  setAuthMode(mode, { updateUrl: false });
  if (!authModal.classList.contains('open')) {
    state.authReturnPath = ['/login', '/register', '/admin/login'].includes(location.pathname) ? '/' : location.pathname;
  }
  authModal.classList.add('open');
  authModal.setAttribute('aria-hidden', 'false');
  if (!options.fromPopState) {
    const authPath = mode === 'register' ? '/register' : mode === 'admin-login' ? '/admin/login' : '/login';
    if (location.pathname !== authPath) history.pushState({ authMode: mode }, '', authPath);
  }
  const focusField = mode === 'register' ? authModal.querySelector('input[name="name"]') : authModal.querySelector('input[name="email"]');
  if (focusField) setTimeout(() => focusField.focus(), 20);
}
function closeAuth(skipHistory = false) {
  if (!authModal.classList.contains('open')) return;
  authModal.classList.remove('open');
  authModal.setAttribute('aria-hidden', 'true');
  if (!skipHistory && ['/login', '/register', '/admin/login'].includes(location.pathname)) {
    const backTo = state.authReturnPath || '/';
    history.replaceState({ page: backTo === '/' ? 'home' : backTo.replace(/^\//, '') }, '', backTo);
  }
}
function setAuthMode(mode, options = {}) {
  state.authMode = mode;
  const register = mode === 'register';
  const admin = mode === 'admin-login';
  document.getElementById('authTitle').innerHTML = register ? 'Make it <em>official.</em>' : admin ? 'Admin <em>login.</em>' : 'Welcome <em>back.</em>';
  document.getElementById('authSubtitle').textContent = register ? 'A free account keeps your trip ideas together.' : admin ? 'Restricted access for TripMate AI administrators.' : 'Sign in to keep your trips close.';
  document.getElementById('authSubmitText').textContent = register ? 'Create account' : admin ? 'Open admin dashboard' : 'Sign in';
  const name = document.querySelector('#nameField');
  name.hidden = !register;
  name.querySelector('input').required = register;
  const confirm = document.querySelector('#confirmPasswordField');
  confirm.hidden = !register;
  confirm.querySelector('input').required = register;
  document.querySelector('.auth-tabs').hidden = admin;
  document.querySelector('#authForm input[name="password"]').autocomplete = register ? 'new-password' : 'current-password';
  document.querySelectorAll('[data-auth-mode]').forEach(tab => tab.classList.toggle('active', tab.dataset.authMode === mode));
  document.getElementById('authError').textContent = '';
  if (options.updateUrl !== false && authModal.classList.contains('open')) {
    const authPath = mode === 'register' ? '/register' : mode === 'admin-login' ? '/admin/login' : '/login';
    if (location.pathname !== authPath) history.replaceState({ authMode: mode }, '', authPath);
  }
}
async function submitAuth(event) {
  event.preventDefault();
  const form = event.currentTarget;
  if (!form.reportValidity()) return;
  const body = Object.fromEntries(new FormData(form));
  body.email = body.email.trim().toLowerCase();
  if (body.name) body.name = body.name.trim();
  const submitButton = form.querySelector('button[type="submit"]');
  submitButton.disabled = true;
  submitButton.querySelector('#authSubmitText').textContent = state.authMode === 'register' ? 'Creating account...'
    : state.authMode === 'admin-login' ? 'Verifying admin...' : 'Signing in...';
  document.getElementById('authError').textContent = '';
  const endpoint = state.authMode === 'register' ? '/auth/register'
    : state.authMode === 'admin-login' ? '/auth/admin-login' : '/auth/user-login';
  try {
    state.user = await api(endpoint, { method: 'POST', body: JSON.stringify(body) });
    closeAuth(true);
    document.getElementById('accountButton').innerHTML = `${escapeHtml(state.user.name.split(' ')[0])} <span>⌄</span>`;
    toastMessage(state.authMode === 'register' ? 'Your account is ready. Let’s plan something.' : 'Welcome back.');
    if (state.authReturnPath && !['/', '/login', '/register', '/admin/login'].includes(state.authReturnPath) && state.user.role === 'ROLE_USER' && state.authReturnPath === '/stays') {
      setPage('stays', { replace: true });
    } else if (state.user.redirect) setPage(state.user.redirect.replace(/^\//, ''), { replace: true });
    else if (['trips','bookings','wishlist','profile','dashboard'].includes(state.page)) renderPage(state.page);
  } catch (error) {
    document.getElementById('authError').textContent = error.message;
  } finally {
    submitButton.disabled = false;
    submitButton.querySelector('#authSubmitText').textContent = state.authMode === 'register' ? 'Create account'
      : state.authMode === 'admin-login' ? 'Open admin dashboard' : 'Sign in';
  }
}
async function signOut() {
  try { await api('/auth/logout', { method: 'POST' }); } catch { /* clear local session state regardless */ }
  state.user = null;
  document.getElementById('accountButton').innerHTML = 'Sign in <span aria-hidden="true">↗</span>';
  toastMessage('You have been signed out.');
  setPage('home');
}
async function saveDestination(id) {
  if (!state.user) return openAuth('login');
  try {
    if (state.page === 'wishlist') {
      await api(`/wishlist/${id}`, { method: 'DELETE' });
      toastMessage('Removed from your wishlist.');
      renderWishlist();
    } else {
      await api(`/wishlist/${id}`, { method: 'POST' });
      toastMessage('Added to your wishlist.');
    }
  }
  catch (error) { toastMessage(error.message); }
}
async function saveTrip() {
  if (!state.plannerRequest) return;
  if (!state.user) return openAuth('login');
  try {
    const saved = await api('/trips', { method: 'POST', body: JSON.stringify(state.plannerRequest) });
    state.savedShareCode = saved.shareCode;
    toastMessage('Trip saved. You can share it from My trips.');
    const button = appView.querySelector('[data-action="save-trip"]');
    if (button) button.textContent = 'Saved to My trips ✓';
  } catch (error) { toastMessage(error.message); }
}
async function updateTrip() {
  if (!state.plannerRequest || !state.editTripId) return;
  try {
    const saved = await api(`/trips/${state.editTripId}`, { method: 'PUT', body: JSON.stringify(state.plannerRequest) });
    state.savedShareCode = saved.shareCode;
    state.editTripId = null;
    state.tripToEdit = null;
    toastMessage('Your saved trip has been updated.');
    renderPlanResult(saved, document.getElementById('plannerResult'), true);
  } catch (error) { toastMessage(error.message); }
}
async function deleteTrip(id) {
  if (!confirm('Delete this saved trip? This cannot be undone.')) return;
  try { await api(`/trips/${id}`, { method: 'DELETE' }); toastMessage('Trip deleted.'); renderPage(state.page); }
  catch (error) { toastMessage(error.message); }
}
async function copyShare(code) {
  const url = `${location.origin}/?share=${encodeURIComponent(code)}`;
  try { await navigator.clipboard.writeText(url); toastMessage('Share link copied.'); }
  catch { window.prompt('Copy this share link', url); }
}
async function copyCurrentPlan() {
  if (state.savedShareCode) return copyShare(state.savedShareCode);
  const plan = state.plannerResult;
  if (!plan) return;
  const text = `${plan.days} days in ${plan.destination} · estimated ${money(plan.estimatedTotal)} for ${plan.travelers} travelers`;
  try { await navigator.clipboard.writeText(text); toastMessage('Trip summary copied. Save the trip to create a share link.'); }
  catch { window.prompt('Copy this trip summary', text); }
}
async function openDestination(id) {
  const place = state.destinations.find(item => item.id === Number(id)) || await api(`/destinations/${id}`).catch(() => null);
  if (!place) return;
  state.selectedDestination = place;
  const modal = document.createElement('div');
  modal.className = 'detail-shell';
  modal.innerHTML = `<article class="detail-panel"><button class="detail-close" aria-label="Close destination details">×</button><img class="detail-cover" src="${imageFor(place)}" alt="${escapeHtml(place.name)}"><div class="detail-content"><div class="eyebrow">${escapeHtml(place.category)}${place.hiddenGem ? ' · LESSER-KNOWN FAVORITE' : ''}</div><h2>${escapeHtml(place.name)}, ${escapeHtml(place.region)}</h2><p>${escapeHtml(place.description)}</p><div class="detail-facts"><span>Best time <strong>${escapeHtml(place.bestTime)}</strong></span><span>Est. stay <strong>${money(place.estimatedCost)} / person</strong></span><span>Guest rating <strong>★ ${Number(place.rating).toFixed(1)}</strong></span></div><p style="margin-top:16px"><strong>Worth a look:</strong> ${escapeHtml(place.attractions)}</p><div class="form-actions"><button class="button button-green" data-page="planner">Plan this trip <span>↗</span></button><button class="small-action" data-action="open-attractions">Nearby attractions</button><button class="small-action" data-action="save-destination" data-id="${place.id}">♡ Save</button><button class="small-action" data-action="place-weather">Weather info</button></div><div class="form-hint" id="detailWeather"></div><form class="admin-form" id="destinationReviewForm" style="margin-top:18px"><label class="form-label">Rating<select name="rating" required><option value="5">★★★★★</option><option value="4">★★★★</option><option value="3">★★★</option><option value="2">★★</option><option value="1">★</option></select></label><label class="form-label">Your review<input name="comment" maxlength="1200" required placeholder="Share a useful detail"></label><div class="form-actions"><button class="small-action" type="submit">Submit review</button></div></form></div></article>`;
  document.body.append(modal);
  modal.querySelector('#destinationReviewForm').addEventListener('submit', async event => {
    event.preventDefault();
    if (!state.user) { openAuth('login'); return; }
    if (state.user.role !== 'ROLE_USER') { toastMessage('Only travelers can submit reviews.'); return; }
    const body = Object.fromEntries(new FormData(event.currentTarget));
    body.destinationId = place.id;
    body.rating = Number(body.rating);
    try { await api('/reviews', {method:'POST', body:JSON.stringify(body)}); toastMessage('Review submitted.'); event.currentTarget.reset(); }
    catch (error) { toastMessage(error.message); }
  });
}

function adminShell(active, content) {
  const nav = [['admin/dashboard','Overview'],['admin/users','Users'],['admin/destinations','Destinations'],['admin/attractions','Attractions'],['admin/stays','Stays'],['admin/trips','Trips'],['admin/reviews','Reviews']];
  return `<section class="admin-shell"><aside class="admin-sidebar"><strong>TripMate<br>Admin</strong><nav class="admin-nav">${nav.map(([page,label]) => `<button data-page="${page}" class="${active === page ? 'active' : ''}">${label}</button>`).join('')}<button data-action="logout">Logout</button></nav></aside><div class="admin-content">${content}</div></section>`;
}
async function renderAdminDashboard() {
  if (!state.user || state.user.role !== 'ROLE_ADMIN') { openAuth('admin-login'); return; }
  appView.innerHTML = adminShell('admin/dashboard','<div class="loading-line">Loading platform overview...</div>');
  try {
    const data = await api('/admin/overview');
    appView.querySelector('.admin-content').innerHTML = `<div class="section-heading"><div><div class="eyebrow">TRIPMATE CONTROL CENTER</div><h1 style="font-size:34px;margin-top:8px">Platform <em>overview.</em></h1></div><button class="small-action" data-action="logout">Secure logout</button></div><div class="admin-metrics"><div class="admin-metric"><span>REGISTERED USERS</span><strong>${data.users}</strong></div><div class="admin-metric"><span>DESTINATIONS</span><strong>${data.destinations}</strong></div><div class="admin-metric"><span>PLANNED TRIPS</span><strong>${data.trips}</strong></div><div class="admin-metric"><span>SAVED PLACES</span><strong>${data.savedDestinations}</strong></div></div><div class="page-layout"><div><h3 style="font:500 20px var(--serif)">Recent registrations</h3><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th></tr></thead><tbody>${data.recentUsers.map(user => `<tr><td>${escapeHtml(user.name)}</td><td>${escapeHtml(user.email)}</td><td>${escapeHtml(user.role.replace('ROLE_', ''))}</td><td><span class="status ${user.accountStatus ? '' : 'disabled'}">${user.accountStatus ? 'Active' : 'Disabled'}</span></td></tr>`).join('')}</tbody></table></div></div><aside class="side-panel"><div class="eyebrow">PLATFORM HEALTH</div><h3>${data.attractions} attractions</h3><p>${data.reviews} submitted reviews are available for moderation.</p></aside></div>`;
  } catch (error) { appView.querySelector('.admin-content').innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
}
async function renderAdminUsers() {
  if (!state.user || state.user.role !== 'ROLE_ADMIN') { openAuth('admin-login'); return; }
  appView.innerHTML = adminShell('admin/users','<div class="section-heading"><div><div class="eyebrow">ACCOUNT CONTROL</div><h1 style="font-size:34px;margin-top:8px">User <em>management.</em></h1></div></div><div id="adminUsersContent"><div class="loading-line">Loading accounts...</div></div>');
  const container = document.getElementById('adminUsersContent');
  async function load(query = '') {
    try {
      const users = await api('/admin/users' + (query ? '?q=' + encodeURIComponent(query) : ''));
      container.innerHTML = `<div class="admin-toolbar"><input class="control-input" id="adminUserSearch" placeholder="Search name or email" value="${escapeHtml(query)}"><button class="small-action" id="adminUserSearchButton">Search</button></div><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Joined</th><th>Actions</th></tr></thead><tbody>${users.map(user => `<tr><td>${escapeHtml(user.name)}</td><td>${escapeHtml(user.email)}</td><td>${escapeHtml(user.role.replace('ROLE_', ''))}</td><td><span class="status ${user.accountStatus ? '' : 'disabled'}">${user.accountStatus ? 'Active' : 'Disabled'}</span></td><td>${escapeHtml(String(user.createdAt || '').slice(0,10))}</td><td>${user.role === 'ROLE_ADMIN' ? 'Protected' : `<button class="small-action" data-admin-action="status" data-id="${user.id}" data-active="${!user.accountStatus}">${user.accountStatus ? 'Disable' : 'Activate'}</button> <button class="small-action danger" data-admin-action="delete-user" data-id="${user.id}">Delete</button>`}</td></tr>`).join('')}</tbody></table></div>`;
    } catch (error) { container.innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
  }
  await load();
  container.addEventListener('click', async event => {
    try {
      if (event.target.id === 'adminUserSearchButton') { await load(document.getElementById('adminUserSearch').value); return; }
      const action = event.target.closest('[data-admin-action]');
      if (!action) return;
      if (action.dataset.adminAction === 'status') await api('/admin/users/' + action.dataset.id + '/status', {method:'PATCH', body:JSON.stringify({active:action.dataset.active === 'true'})});
      if (action.dataset.adminAction === 'delete-user' && confirm('Delete this user and their private activity?')) await api('/admin/users/' + action.dataset.id, {method:'DELETE'});
      await load(document.getElementById('adminUserSearch')?.value || '');
    } catch (error) { toastMessage(error.message); }
  });
}
async function renderAdminDestinations() {
  if (!state.user || state.user.role !== 'ROLE_ADMIN') { openAuth('admin-login'); return; }
  appView.innerHTML = adminShell('admin/destinations','<div class="section-heading"><div><div class="eyebrow">CATALOG CONTROL</div><h1 style="font-size:34px;margin-top:8px">Destination <em>management.</em></h1></div></div><div id="adminDestinationContent"><div class="loading-line">Loading destinations...</div></div>');
  const container = document.getElementById('adminDestinationContent');
  async function load() {
    try {
      const places = await api('/destinations');
      container.innerHTML = `<form class="admin-form" id="destinationAdminForm"><label class="form-label">Name<input name="name" required></label><label class="form-label">Region<input name="region" required></label><label class="form-label">Category<input name="category" required></label><label class="form-label">Best time<input name="bestTime" required></label><label class="form-label">Estimated cost<input name="estimatedCost" type="number" min="0" required></label><label class="form-label">Rating<input name="rating" type="number" min="0" max="5" step="0.1" value="4.5" required></label><label class="form-label full">Description<input name="description" required></label><label class="form-label full">Image URL<input name="imageUrl" type="url" required></label><label class="form-label full">Attractions<input name="attractions" required></label><label class="form-label"><input type="checkbox" name="hiddenGem"> Hidden gem</label><div class="form-actions"><button class="button button-green" type="submit">Add destination</button></div></form><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Name</th><th>Region</th><th>Category</th><th>Est. cost</th><th>Actions</th></tr></thead><tbody>${places.map(place => `<tr><td>${escapeHtml(place.name)}</td><td>${escapeHtml(place.region)}</td><td>${escapeHtml(place.category)}</td><td>${money(place.estimatedCost)}</td><td><button class="small-action danger" data-admin-action="delete-destination" data-id="${place.id}">Delete</button></td></tr>`).join('')}</tbody></table></div>`;
      document.getElementById('destinationAdminForm').addEventListener('submit', async event => {
        event.preventDefault(); const form = event.currentTarget; const raw = Object.fromEntries(new FormData(form));
        raw.estimatedCost = Number(raw.estimatedCost); raw.rating = Number(raw.rating); raw.hiddenGem = form.elements.hiddenGem.checked;
        try { await api('/admin/destinations', {method:'POST', body:JSON.stringify(raw)}); toastMessage('Destination added.'); await load(); }
        catch (error) { toastMessage(error.message); }
      });
    } catch (error) { container.innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
  }
  await load();
  container.addEventListener('click', async event => {
    const action = event.target.closest('[data-admin-action="delete-destination"]');
    if (action && confirm('Delete this destination?')) {
      try { await api('/admin/destinations/' + action.dataset.id, {method:'DELETE'}); await load(); }
      catch (error) { toastMessage(error.message); }
    }
  });
}
async function renderAdminAttractions() {
  if (!state.user || state.user.role !== 'ROLE_ADMIN') { openAuth('admin-login'); return; }
  appView.innerHTML = adminShell('admin/attractions','<div class="section-heading"><div><div class="eyebrow">PLACE DETAILS</div><h1 style="font-size:34px;margin-top:8px">Attraction <em>management.</em></h1></div></div><div id="adminAttractionContent"><div class="loading-line">Loading attractions...</div></div>');
  const container = document.getElementById('adminAttractionContent');
  async function load() {
    try {
      const [places, items] = await Promise.all([api('/destinations'), api('/admin/attractions')]);
      container.innerHTML = `<form class="admin-form" id="attractionAdminForm"><label class="form-label">Destination<select name="destinationId" required>${places.map(place => `<option value="${place.id}">${escapeHtml(place.name)}</option>`).join('')}</select></label><label class="form-label">Name<input name="name" required></label><label class="form-label">Entry fee<input name="entryFee" type="number" min="0" value="0" required></label><label class="form-label">Visit minutes<input name="estimatedMinutes" type="number" min="1" value="60" required></label><label class="form-label full">Description<input name="description" required></label><label class="form-label">Image URL<input name="imageUrl" type="url"></label><label class="form-label">Location<input name="location"></label><div class="form-actions"><button class="button button-green" type="submit">Add attraction</button></div></form><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Destination</th><th>Name</th><th>Fee</th><th>Minutes</th><th>Action</th></tr></thead><tbody>${items.map(item => `<tr><td>${escapeHtml(item.destinationName)}</td><td>${escapeHtml(item.name)}</td><td>${money(item.entryFee)}</td><td>${item.estimatedMinutes}</td><td><button class="small-action danger" data-admin-action="delete-attraction" data-id="${item.id}">Delete</button></td></tr>`).join('')}</tbody></table></div>`;
      document.getElementById('attractionAdminForm').addEventListener('submit', async event => {
        event.preventDefault(); const form = event.currentTarget; const raw = Object.fromEntries(new FormData(form));
        raw.destinationId = Number(raw.destinationId); raw.entryFee = Number(raw.entryFee); raw.estimatedMinutes = Number(raw.estimatedMinutes);
        try { await api('/admin/attractions', {method:'POST', body:JSON.stringify(raw)}); toastMessage('Attraction added.'); await load(); }
        catch (error) { toastMessage(error.message); }
      });
    } catch (error) { container.innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
  }
  await load();
  container.addEventListener('click', async event => {
    const action = event.target.closest('[data-admin-action="delete-attraction"]');
    if (action && confirm('Delete this attraction?')) {
      try { await api('/admin/attractions/' + action.dataset.id, {method:'DELETE'}); await load(); }
      catch (error) { toastMessage(error.message); }
    }
  });
}
async function renderAdminTrips() {
  if (!state.user || state.user.role !== 'ROLE_ADMIN') { openAuth('admin-login'); return; }
  appView.innerHTML = adminShell('admin/trips','<div class="section-heading"><div><div class="eyebrow">PLANNING ACTIVITY</div><h1 style="font-size:34px;margin-top:8px">Trip <em>management.</em></h1></div></div><div id="adminTripsContent"><div class="loading-line">Loading trips...</div></div>');
  try {
    const trips = await api('/admin/trips');
    document.getElementById('adminTripsContent').innerHTML = `<div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Traveler</th><th>Destination</th><th>Days</th><th>Travelers</th><th>Est. cost</th><th>Date</th></tr></thead><tbody>${trips.map(trip=>`<tr><td>${escapeHtml(trip.ownerName)}<br><small>${escapeHtml(trip.ownerEmail)}</small></td><td>${escapeHtml(trip.destination)}</td><td>${trip.days}</td><td>${trip.travelers}</td><td>${money(trip.estimatedCost)}</td><td>${trip.startDate || '-'}</td></tr>`).join('')}</tbody></table></div>`;
  } catch (error) { document.getElementById('adminTripsContent').innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
}
async function renderAdminReviews() {
  if (!state.user || state.user.role !== 'ROLE_ADMIN') { openAuth('admin-login'); return; }
  appView.innerHTML = adminShell('admin/reviews','<div class="section-heading"><div><div class="eyebrow">COMMUNITY FEEDBACK</div><h1 style="font-size:34px;margin-top:8px">Review <em>moderation.</em></h1></div></div><div id="adminReviewsContent"><div class="loading-line">Loading reviews...</div></div>');
  const container = document.getElementById('adminReviewsContent');
  async function load() {
    try {
      const items = await api('/admin/reviews');
      container.innerHTML = `<div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>User</th><th>Place</th><th>Rating</th><th>Comment</th><th>Status</th><th>Action</th></tr></thead><tbody>${items.map(review=>`<tr><td>${escapeHtml(review.userName)}</td><td>${escapeHtml(review.destination)}</td><td>${'★'.repeat(review.rating)}</td><td>${escapeHtml(review.comment)}</td><td><span class="status ${review.visible?'':'disabled'}">${review.visible?'Visible':'Hidden'}</span></td><td><button class="small-action" data-admin-action="toggle-review" data-id="${review.id}" data-active="${!review.visible}">${review.visible?'Hide':'Show'}</button> <button class="small-action danger" data-admin-action="delete-review" data-id="${review.id}">Delete</button></td></tr>`).join('')}</tbody></table></div>`;
    } catch (error) { container.innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
  }
  await load();
  container.addEventListener('click', async event => {
    const action = event.target.closest('[data-admin-action]');
    if (!action) return;
    try {
      if (action.dataset.adminAction === 'toggle-review') await api('/admin/reviews/' + action.dataset.id + '/visibility', {method:'PATCH', body:JSON.stringify({active:action.dataset.active === 'true'})});
      if (action.dataset.adminAction === 'delete-review' && confirm('Delete this review?')) await api('/admin/reviews/' + action.dataset.id, {method:'DELETE'});
      await load();
    } catch (error) { toastMessage(error.message); }
  });
}
async function renderUserDashboard() { if(!state.user || state.user.role !== 'ROLE_USER'){openAuth('login');return;} appView.innerHTML=pageHeading('YOUR TRAVEL DESK',`Welcome, <em>${escapeHtml(state.user.name.split(' ')[0])}.</em>`,'Your next journey is closer than it looks.','<button class="button button-green" data-page="planner">Plan a trip <span>↗</span></button>'); const [trips,bookings,wishlist,places]=await Promise.all([api('/trips').catch(()=>[]),api('/bookings').catch(()=>[]),api('/wishlist').catch(()=>[]),api('/destinations').catch(()=>[])]); appView.innerHTML+=`<div class="stat-row"><div class="stat-box"><span>Saved trips</span><strong>${trips.length}</strong></div><div class="stat-box"><span>Stay bookings</span><strong>${bookings.length}</strong></div><div class="stat-box"><span>Wishlist places</span><strong>${wishlist.length}</strong></div></div><div class="page-layout"><div><h3 style="font:500 21px var(--serif)">Recent trips</h3>${trips.length?`<div class="trip-list">${trips.slice(0,3).map(trip=>`<article class="trip-item"><div><h3>${escapeHtml(trip.destination)}</h3><p>${trip.days} days · est. ${money(trip.estimatedCost)}</p></div><button class="small-action" data-page="trips">View</button></article>`).join('')}</div>`:'<p class="form-hint">No saved trips yet. Your first itinerary can start below.</p>'}<h3 style="font:500 21px var(--serif);margin-top:24px">Stay bookings</h3>${bookings.length?`<div class="trip-list">${bookings.slice(0,2).map(b=>`<article class="trip-item"><div><h3>${escapeHtml(b.stayName)}</h3><p>${escapeHtml(b.roomName)} · ${escapeHtml(b.checkIn)} to ${escapeHtml(b.checkOut)} · ${money(b.totalPrice)} · ${escapeHtml(b.status)}</p></div><button class="small-action" data-page="bookings">View</button></article>`).join('')}</div>`:'<p class="form-hint">No stay reservations yet. Browse approved stays to reserve a room.</p>'}</div><aside class="side-panel"><div class="eyebrow">QUICK ACTIONS</div><h3>Keep moving.</h3><p>Find a stay, plan a trip, estimate a budget, or ask the travel assistant.</p><div class="form-actions"><button class="small-action" data-page="stays">Stays</button><button class="small-action" data-page="bookings">My bookings</button><button class="small-action" data-page="explore">Explore</button><button class="small-action" data-page="budget">Budget</button><button class="small-action" data-page="assistant">Ask</button></div></aside></div><section class="section-block" style="padding-top:55px"><div class="section-heading"><div><div class="eyebrow">PICKED FOR YOU</div><h2>Recommended <em>places.</em></h2></div></div><div class="app-destination-grid">${places.slice(0,3).map(destinationCard).join('')}</div></section>`; }
function defaultStayDates() {
  const today = new Date();
  const inDate = new Date(today.getTime() + 7 * 86400000).toISOString().slice(0, 10);
  const outDate = new Date(today.getTime() + 9 * 86400000).toISOString().slice(0, 10);
  return { checkIn: inDate, checkOut: outDate };
}
function stayCard(stay) {
  const chips = (stay.amenities || []).slice(0, 4).map(a => `<span class="stay-chip">${escapeHtml(a)}</span>`).join('');
  return `<article class="stay-card">
    <div class="stay-card-media">
      <img src="${escapeHtml(stay.imageUrl)}" alt="${escapeHtml(stay.name)}" loading="lazy">
      <span class="stay-badge ${stay.available ? '' : 'unavailable'}">${stay.available ? `${stay.availableRooms} room${stay.availableRooms === 1 ? '' : 's'} left` : 'Unavailable'}</span>
    </div>
    <div class="stay-card-body">
      <div class="stay-card-meta"><span>${escapeHtml(stay.type)} · ${escapeHtml(stay.destinationName)}</span><span>★ ${Number(stay.guestRating).toFixed(1)} (${stay.reviewCount || 0})</span></div>
      <h3>${escapeHtml(stay.name)}</h3>
      <p class="stay-card-desc">${escapeHtml(stay.description)}</p>
      <div class="stay-amenities">${chips}</div>
      <div class="stay-card-foot">
        <div class="stay-price">${money(stay.pricePerNight)}<small>per night · est. ${money(stay.estimatedStayCost)} total</small></div>
        <div style="display:flex;gap:6px">
          <button type="button" class="small-action" data-action="save-stay" data-id="${stay.id}" title="Save stay">♡</button>
          <button type="button" class="button button-green" style="min-height:36px;padding:0 13px;gap:6px;font-size:11px" data-action="open-stay" data-id="${stay.id}">View &amp; book</button>
        </div>
      </div>
    </div>
  </article>`;
}
async function renderStays() {
  const dates = state.staySearch || { ...defaultStayDates(), destination: '', type: '', maxPrice: '', guests: 2, rooms: 1, onlyAvailable: false, sort: 'rating' };
  state.staySearch = dates;
  let types = ['Hotel', 'Resort', 'Homestay', 'Hostel', 'Villa', 'Guest House', 'Budget Lodge', 'Luxury Stay'];
  try { types = await api('/stays/types'); } catch { /* fallback to default types */ }
  appView.innerHTML = `${pageHeading('STAYS & ACCOMMODATIONS', 'Find somewhere <em>to wake up.</em>', 'Approved hotels, resorts, homestays, villas and budget stays with real availability.', '<button type="button" class="button button-dark" data-page="bookings">My bookings <span>↗</span></button>')}
    <form class="stay-filters" id="stayFilterForm">
      <label class="form-label">Destination or name<input name="destination" placeholder="Coorg, Goa, Hampi..." value="${escapeHtml(dates.destination || '')}"></label>
      <label class="form-label">Stay type<select name="type"><option value="">All types</option>${types.map(t => `<option value="${escapeHtml(t)}" ${dates.type === t ? 'selected' : ''}>${escapeHtml(t)}</option>`).join('')}</select></label>
      <label class="form-label">Check-in<input name="checkIn" type="date" min="${new Date().toISOString().slice(0,10)}" value="${escapeHtml(dates.checkIn)}"></label>
      <label class="form-label">Check-out<input name="checkOut" type="date" min="${new Date().toISOString().slice(0,10)}" value="${escapeHtml(dates.checkOut)}"></label>
      <label class="form-label">Guests<input name="guests" type="number" min="1" max="20" value="${Number(dates.guests || 2)}"></label>
      <label class="form-label">Rooms<input name="rooms" type="number" min="1" max="10" value="${Number(dates.rooms || 1)}"></label>
      <label class="form-label">Max price / night (₹)<input name="maxPrice" type="number" min="0" step="500" placeholder="Any price" value="${escapeHtml(dates.maxPrice || '')}"></label>
      <label class="form-label">Sort by<select name="sort"><option value="rating" ${dates.sort==='rating'?'selected':''}>Top rated</option><option value="price-asc" ${dates.sort==='price-asc'?'selected':''}>Price: low to high</option><option value="price-desc" ${dates.sort==='price-desc'?'selected':''}>Price: high to low</option><option value="stars" ${dates.sort==='stars'?'selected':''}>Star rating</option></select></label>
      <div class="form-actions">
        <button class="button button-green" type="submit">Search stays <span>↗</span></button>
        <label class="filter-chip" style="display:inline-flex;align-items:center;gap:6px;cursor:pointer"><input type="checkbox" name="onlyAvailable" ${dates.onlyAvailable ? 'checked' : ''}> Only available</label>
        <button class="small-action" type="button" id="resetStayFilters">Reset</button>
      </div>
    </form>
    <div class="stay-grid" id="stayGrid"><div class="loading-line">Finding stays...</div></div>`;
  const form = document.getElementById('stayFilterForm');
  async function loadStays() {
    const raw = Object.fromEntries(new FormData(form));
    const search = {
      destination: (raw.destination || '').trim(),
      type: raw.type || '',
      checkIn: raw.checkIn || '',
      checkOut: raw.checkOut || '',
      guests: Number(raw.guests || 2),
      rooms: Number(raw.rooms || 1),
      maxPrice: raw.maxPrice ? Number(raw.maxPrice) : '',
      sort: raw.sort || 'rating',
      onlyAvailable: form.elements.onlyAvailable.checked
    };
    state.staySearch = search;
    const params = new URLSearchParams();
    if (search.destination) params.set('destination', search.destination);
    if (search.type) params.set('type', search.type);
    if (search.checkIn) params.set('checkIn', search.checkIn);
    if (search.checkOut) params.set('checkOut', search.checkOut);
    if (search.guests) params.set('guests', String(search.guests));
    if (search.rooms) params.set('rooms', String(search.rooms));
    if (search.maxPrice !== '') params.set('maxPrice', String(search.maxPrice));
    if (search.sort) params.set('sort', search.sort);
    if (search.onlyAvailable) params.set('onlyAvailable', 'true');
    const grid = document.getElementById('stayGrid');
    if (!grid) return;
    grid.innerHTML = '<div class="loading-line">Searching approved stays...</div>';
    try {
      const items = await api('/stays?' + params.toString());
      grid.innerHTML = items.length ? items.map(stayCard).join('') : '<div class="empty-state">No stays match those filters yet. Try a wider destination, date range, or price.</div>';
    } catch (error) {
      grid.innerHTML = `<div class="empty-state">${escapeHtml(error.message)}</div>`;
    }
  }
  form.addEventListener('submit', event => { event.preventDefault(); loadStays(); });
  document.getElementById('resetStayFilters').addEventListener('click', () => {
    state.staySearch = { ...defaultStayDates(), destination: '', type: '', maxPrice: '', guests: 2, rooms: 1, onlyAvailable: false, sort: 'rating' };
    renderStays();
  });
  await loadStays();
}
async function toggleStayWishlist(stayId) {
  if (!state.user) return openAuth('login');
  if (state.user.role !== 'ROLE_USER') { toastMessage('Sign in as a traveler to save stays.'); return; }
  try {
    await api(`/stay-wishlist/${stayId}`, { method: 'POST' });
    toastMessage('Stay saved to your wishlist.');
  } catch (error) { toastMessage(error.message); }
}
async function openStay(id) {
  const ctx = state.staySearch || defaultStayDates();
  const params = new URLSearchParams();
  if (ctx.checkIn) params.set('checkIn', ctx.checkIn);
  if (ctx.checkOut) params.set('checkOut', ctx.checkOut);
  if (ctx.guests) params.set('guests', String(ctx.guests));
  if (ctx.rooms) params.set('rooms', String(ctx.rooms));
  let stay;
  try { stay = await api(`/stays/${id}?` + params.toString()); }
  catch (error) { toastMessage(error.message); return; }
  document.querySelector('.detail-shell')?.remove();
  const modal = document.createElement('div');
  modal.className = 'detail-shell';
  const rooms = stay.rooms || [];
  let selectedRoomId = rooms.find(r => r.availableRooms >= Number(ctx.rooms || 1))?.id || rooms[0]?.id || null;
  const images = stay.images || [];
  modal.innerHTML = `<article class="detail-panel">
    <button type="button" class="detail-close" aria-label="Close stay details">×</button>
    <img class="detail-cover" id="stayMainImage" src="${escapeHtml(stay.imageUrl)}" alt="${escapeHtml(stay.name)}">
    <div class="detail-content">
      <div class="eyebrow">${escapeHtml(stay.type)} · ${escapeHtml(stay.destinationName)}, ${escapeHtml(stay.region)}</div>
      <h2>${escapeHtml(stay.name)}</h2>
      <p>${escapeHtml(stay.description)}</p>
      <div class="detail-facts">
        <span>Location <strong>${escapeHtml(stay.address)}</strong></span>
        <span>Rating <strong>★ ${Number(stay.guestRating).toFixed(1)} (${Number(stay.starRating).toFixed(0)}-star)</strong></span>
        <span>Check-in / out <strong>${escapeHtml(stay.checkInTime || '14:00')} / ${escapeHtml(stay.checkOutTime || '11:00')}</strong></span>
        <span>From <strong>${money(stay.pricePerNight)} / night</strong></span>
      </div>
      ${images.length > 1 ? `<div class="stay-gallery">${images.map(img => `<img src="${escapeHtml(img.imageUrl)}" alt="${escapeHtml(img.caption || stay.name)}" data-gallery-src="${escapeHtml(img.imageUrl)}">`).join('')}</div>` : ''}
      <div class="stay-amenities" style="margin-top:14px">${(stay.amenities || []).map(a => `<span class="stay-chip">${escapeHtml(a)}</span>`).join('')}</div>
      <p style="margin-top:12px"><strong>Cancellation policy:</strong> ${escapeHtml(stay.cancellationPolicy || 'Contact property for policy.')} · <a href="${escapeHtml(stay.mapUrl)}" target="_blank" rel="noreferrer">Open map ↗</a></p>
      <h3 style="font:500 21px var(--serif);margin:18px 0 8px">Select a room</h3>
      <div class="stay-room-list" id="stayRoomList">${rooms.length ? rooms.map(r => `<div class="stay-room-card ${r.id === selectedRoomId ? 'selected' : ''}" data-room-id="${r.id}">
        <div><h4>${escapeHtml(r.name)}</h4><p>Up to ${r.maxOccupancy} guest${r.maxOccupancy===1?'':'s'} · ${escapeHtml(r.bedType || 'Standard bed')}${r.sizeSqm ? ` · ${r.sizeSqm} m²` : ''}</p><p>${escapeHtml(r.facilities || '')}</p></div>
        <div style="text-align:right"><div class="stay-price">${money(r.pricePerNight)}<small>per night</small></div><span class="status-badge ${r.availableRooms > 0 ? '' : 'cancelled'}">${r.availableRooms > 0 ? `${r.availableRooms} available` : 'Sold out'}</span></div>
      </div>`).join('') : '<p class="form-hint">No rooms have been added for this stay yet.</p>'}</div>
      ${rooms.length ? `<form class="stay-booking-box" id="stayBookingForm">
        <h3>Reserve your stay</h3>
        <div class="form-grid">
          <label class="form-label">Check-in<input name="checkIn" type="date" min="${new Date().toISOString().slice(0,10)}" value="${escapeHtml(ctx.checkIn || defaultStayDates().checkIn)}" required></label>
          <label class="form-label">Check-out<input name="checkOut" type="date" min="${new Date().toISOString().slice(0,10)}" value="${escapeHtml(ctx.checkOut || defaultStayDates().checkOut)}" required></label>
          <label class="form-label">Guests<input name="guests" type="number" min="1" max="20" value="${Number(ctx.guests || 2)}" required></label>
          <label class="form-label">Rooms<input name="rooms" type="number" min="1" max="10" value="${Number(ctx.rooms || 1)}" required></label>
          <label class="form-label">Guest name<input name="guestName" value="${escapeHtml(state.user?.name || '')}" required placeholder="Full name"></label>
          <label class="form-label">Phone number<input name="guestPhone" placeholder="+91 98765 43210"></label>
          <label class="form-label full-width">Special requests (optional)<input name="specialRequests" maxlength="600" placeholder="Early check-in, extra bed, dietary notes..."></label>
        </div>
        <div class="stay-booking-summary"><span id="bookingEstimateLabel">Estimate</span><strong id="bookingEstimateTotal">${money(stay.pricePerNight)}</strong></div>
        <div class="form-error" id="bookingError" role="alert"></div>
        <div class="form-actions">
          <button type="button" class="small-action" id="checkStayAvailability">Check availability</button>
          <button type="submit" class="button button-green">${state.user ? 'Confirm reservation' : 'Sign in to book'} <span>↗</span></button>
        </div>
      </form>` : ''}
      <div id="bookingConfirmation"></div>
    </div>
  </article>`;
  document.body.append(modal);
  modal.querySelectorAll('[data-gallery-src]').forEach(img => img.addEventListener('click', () => {
    modal.querySelector('#stayMainImage').src = img.dataset.gallerySrc;
  }));
  const form = modal.querySelector('#stayBookingForm');
  function getSelectedRoom() { return rooms.find(r => r.id === selectedRoomId) || rooms[0]; }
  function updateEstimate() {
    if (!form) return;
    const room = getSelectedRoom();
    const inVal = form.elements.checkIn.value;
    const outVal = form.elements.checkOut.value;
    const roomCount = Math.max(1, Number(form.elements.rooms.value || 1));
    const nights = inVal && outVal ? Math.max(0, Math.round((new Date(outVal) - new Date(inVal)) / 86400000)) : 0;
    const label = modal.querySelector('#bookingEstimateLabel');
    const total = modal.querySelector('#bookingEstimateTotal');
    if (room && nights > 0) {
      label.textContent = `${room.name} · ${nights} night${nights===1?'':'s'} × ${roomCount} room${roomCount===1?'':'s'} (${room.availableRooms} available)`;
      total.textContent = money(room.pricePerNight * nights * roomCount);
    } else {
      label.textContent = 'Select valid check-in and check-out dates';
      total.textContent = '—';
    }
  }
  modal.querySelectorAll('[data-room-id]').forEach(card => card.addEventListener('click', () => {
    selectedRoomId = Number(card.dataset.roomId);
    modal.querySelectorAll('[data-room-id]').forEach(c => c.classList.toggle('selected', c === card));
    updateEstimate();
  }));
  if (form) {
    ['checkIn', 'checkOut', 'rooms'].forEach(name => form.elements[name].addEventListener('change', updateEstimate));
    updateEstimate();
    modal.querySelector('#checkStayAvailability').addEventListener('click', async () => {
      const checkIn = form.elements.checkIn.value;
      const checkOut = form.elements.checkOut.value;
      const err = modal.querySelector('#bookingError');
      err.textContent = '';
      try {
        const res = await api(`/stays/${stay.id}/availability?checkIn=${encodeURIComponent(checkIn)}&checkOut=${encodeURIComponent(checkOut)}`);
        (res.rooms || []).forEach(updated => {
          const local = rooms.find(r => r.id === updated.id);
          if (local) local.availableRooms = updated.availableRooms;
          const badge = modal.querySelector(`[data-room-id="${updated.id}"] .status-badge`);
          if (badge) {
            badge.textContent = updated.availableRooms > 0 ? `${updated.availableRooms} available` : 'Sold out';
            badge.classList.toggle('cancelled', updated.availableRooms <= 0);
          }
        });
        updateEstimate();
        toastMessage(res.available ? 'Rooms are available for those dates.' : 'No rooms available for those dates.');
      } catch (error) { err.textContent = error.message; }
    });
    form.addEventListener('submit', async event => {
      event.preventDefault();
      if (!state.user) { modal.remove(); openAuth('login'); return; }
      if (state.user.role !== 'ROLE_USER') { modal.querySelector('#bookingError').textContent = 'Use a traveler account to book a stay.'; return; }
      if (!form.reportValidity()) return;
      const room = getSelectedRoom();
      const raw = Object.fromEntries(new FormData(form));
      const err = modal.querySelector('#bookingError');
      err.textContent = '';
      const btn = form.querySelector('button[type="submit"]');
      btn.disabled = true;
      try {
        const booking = await api(`/stays/${stay.id}/bookings`, {
          method: 'POST',
          body: JSON.stringify({
            roomTypeId: room.id,
            checkIn: raw.checkIn,
            checkOut: raw.checkOut,
            guests: Number(raw.guests),
            rooms: Number(raw.rooms),
            guestName: raw.guestName.trim(),
            guestPhone: (raw.guestPhone || '').trim(),
            specialRequests: (raw.specialRequests || '').trim()
          })
        });
        form.hidden = true;
        modal.querySelector('#bookingConfirmation').innerHTML = `<div class="result-panel"><div class="eyebrow">RESERVATION CONFIRMED</div><h3>Booking ${escapeHtml(booking.bookingCode)}</h3><p>${escapeHtml(booking.stayName)} — ${escapeHtml(booking.roomName)} (${booking.rooms} room${booking.rooms===1?'':'s'}, ${booking.nights} night${booking.nights===1?'':'s'}) from ${escapeHtml(booking.checkIn)} to ${escapeHtml(booking.checkOut)}. Total: <strong>${money(booking.totalPrice)}</strong>.</p><div class="form-actions"><button type="button" class="button button-green" data-page="bookings">View my bookings <span>↗</span></button></div></div>`;
        toastMessage('Reservation confirmed.');
      } catch (error) {
        err.textContent = error.message;
      } finally {
        btn.disabled = false;
      }
    });
  }
}
async function renderBookings() {
  appView.innerHTML = `${pageHeading('MY RESERVATIONS', 'Your booked <em>stays.</em>', 'View confirmed reservations, booking codes, and manage cancellations.', '<button type="button" class="button button-green" data-page="stays">Browse stays <span>↗</span></button>')}<div id="bookingsContent"><div class="loading-line">Loading your bookings...</div></div>`;
  const host = document.getElementById('bookingsContent');
  try {
    const items = await api('/bookings');
    host.innerHTML = items.length ? `<div class="trip-list">${items.map(b => `<article class="trip-item"><div><div style="display:flex;align-items:center;gap:8px;margin-bottom:4px"><h3>${escapeHtml(b.stayName)}</h3><span class="status-badge ${b.status==='CANCELLED'?'cancelled':''}">${escapeHtml(b.status)}</span></div><p><strong>${escapeHtml(b.bookingCode)}</strong> · ${escapeHtml(b.roomName)} · ${b.rooms} room${b.rooms===1?'':'s'} · ${b.guests} guest${b.guests===1?'':'s'}</p><p>${escapeHtml(b.checkIn)} to ${escapeHtml(b.checkOut)} (${b.nights} night${b.nights===1?'':'s'}) · Total: <strong>${money(b.totalPrice)}</strong></p></div><div class="trip-item-actions">${b.status === 'CONFIRMED' ? `<button type="button" class="small-action danger" data-action="cancel-booking" data-id="${b.id}">Cancel booking</button>` : ''}</div></article>`).join('')}</div>` : '<div class="empty-state">No stay bookings yet. Explore approved stays to reserve a room.</div><button type="button" class="button button-green" data-page="stays">Find a stay <span>↗</span></button>';
  } catch (error) {
    host.innerHTML = (error.status === 401 || error.status === 403) ? signInPrompt('Sign in with your traveler account to view and manage your stay bookings.') : `<div class="result-panel">${escapeHtml(error.message)}</div>`;
  }
}
async function renderAdminStays() {
  if (!state.user || state.user.role !== 'ROLE_ADMIN') { openAuth('admin-login'); return; }
  appView.innerHTML = adminShell('admin/stays', `<div class="section-heading"><div><div class="eyebrow">ACCOMMODATION CONTROL</div><h1 style="font-size:34px;margin-top:8px">Stay <em>management.</em></h1></div></div><div class="admin-subtabs"><button type="button" class="small-action active" data-stay-tab="listings">Listings &amp; rooms</button><button type="button" class="small-action" data-stay-tab="bookings">Guest bookings</button></div><div id="adminStaysContent"><div class="loading-line">Loading stays...</div></div>`);
  const container = document.getElementById('adminStaysContent');
  let activeTab = 'listings';
  let editingStayId = null;
  let places = [];
  let stayTypes = ['Hotel', 'Resort', 'Homestay', 'Hostel', 'Villa', 'Guest House', 'Budget Lodge', 'Luxury Stay'];
  try {
    [places, stayTypes] = await Promise.all([api('/destinations'), api('/stays/types').catch(() => stayTypes)]);
  } catch (error) { container.innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`; return; }

  async function loadListings() {
    try {
      const items = await api('/admin/stays');
      const editing = editingStayId ? items.find(s => s.id === editingStayId) : null;
      container.innerHTML = `<form class="admin-form" id="stayAdminForm">
        <div class="full"><strong>${editing ? `Edit stay: ${escapeHtml(editing.name)}` : 'Add a new accommodation listing'}</strong></div>
        <label class="form-label">Destination<select name="destinationId" required>${places.map(p => `<option value="${p.id}" ${editing?.destinationId===p.id?'selected':''}>${escapeHtml(p.name)}</option>`).join('')}</select></label>
        <label class="form-label">Stay name<input name="name" required value="${escapeHtml(editing?.name || '')}"></label>
        <label class="form-label">Type<select name="type">${stayTypes.map(t => `<option value="${escapeHtml(t)}" ${editing?.type===t?'selected':''}>${escapeHtml(t)}</option>`).join('')}</select></label>
        <label class="form-label">Locality<input name="locality" value="${escapeHtml(editing?.locality || '')}"></label>
        <label class="form-label full">Address<input name="address" required value="${escapeHtml(editing?.address || '')}"></label>
        <label class="form-label">Price / night (₹)<input name="pricePerNight" type="number" min="0" required value="${editing ? Number(editing.pricePerNight) : 2500}"></label>
        <label class="form-label">Star rating (0-5)<input name="starRating" type="number" min="0" max="5" step="0.5" value="${editing ? Number(editing.starRating) : 4}"></label>
        <label class="form-label">Guest rating (0-5)<input name="guestRating" type="number" min="0" max="5" step="0.1" value="${editing ? Number(editing.guestRating) : 4.5}"></label>
        <label class="form-label">Amenities (comma-separated)<input name="amenities" value="${escapeHtml(editing?.amenityText || 'wifi,breakfast,parking')}"></label>
        <label class="form-label full">Description<textarea name="description" required>${escapeHtml(editing?.description || '')}</textarea></label>
        <label class="form-label full">Image URL<input name="imageUrl" type="url" placeholder="https://..." value="${escapeHtml(editing?.imageUrl || '')}"></label>
        <label class="form-label full">Cancellation policy<input name="cancellationPolicy" value="${escapeHtml(editing?.cancellationPolicy || 'Free cancellation up to 48 hours before check-in.')}"></label>
        ${editing ? '' : `<label class="form-label">Initial room type name<input name="roomName" value="Standard Double"></label><label class="form-label">Initial room count<input name="roomCount" type="number" min="1" value="6"></label>`}
        <label class="form-label"><input type="checkbox" name="featured" ${editing?.featured ? 'checked' : ''}> Featured stay</label>
        <div class="form-actions"><button class="button button-green" type="submit">${editing ? 'Save changes' : 'Add stay'}</button>${editing ? '<button type="button" class="small-action" id="cancelStayEdit">Cancel edit</button>' : ''}</div>
      </form>
      <div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Stay</th><th>Destination</th><th>Type</th><th>Price</th><th>Rooms</th><th>Status</th><th>Actions</th></tr></thead><tbody>${items.map(s => `<tr>
        <td><strong>${escapeHtml(s.name)}</strong></td>
        <td>${escapeHtml(s.destinationName)}</td>
        <td>${escapeHtml(s.type)}</td>
        <td>${money(s.pricePerNight)}</td>
        <td>${s.roomsCount ?? 0}</td>
        <td><span class="status ${s.status==='APPROVED'?'':'disabled'}">${escapeHtml(s.status)}</span></td>
        <td style="white-space:nowrap">
          <button type="button" class="small-action" data-stay-action="edit" data-id="${s.id}">Edit</button>
          <button type="button" class="small-action" data-stay-action="rooms" data-id="${s.id}" data-name="${escapeHtml(s.name)}">Rooms</button>
          ${s.status !== 'APPROVED' ? `<button type="button" class="small-action" data-stay-action="status" data-status="APPROVED" data-id="${s.id}">Approve</button>` : `<button type="button" class="small-action" data-stay-action="status" data-status="REJECTED" data-id="${s.id}">Reject</button>`}
          <button type="button" class="small-action danger" data-stay-action="delete" data-id="${s.id}">Delete</button>
        </td>
      </tr>`).join('')}</tbody></table></div>
      <div id="adminStayRoomsPanel" style="margin-top:18px"></div>`;
      const form = document.getElementById('stayAdminForm');
      form.addEventListener('submit', async event => {
        event.preventDefault();
        const raw = Object.fromEntries(new FormData(form));
        const payload = {
          destinationId: Number(raw.destinationId),
          name: raw.name.trim(),
          type: raw.type,
          description: raw.description.trim(),
          address: raw.address.trim(),
          locality: (raw.locality || '').trim(),
          latitude: null,
          longitude: null,
          pricePerNight: Number(raw.pricePerNight),
          starRating: Number(raw.starRating || 4),
          guestRating: Number(raw.guestRating || 4.5),
          amenities: (raw.amenities || '').trim(),
          checkInTime: '14:00',
          checkOutTime: '11:00',
          cancellationPolicy: (raw.cancellationPolicy || '').trim(),
          contactPhone: '+91-98765-43210',
          contactEmail: 'stay@tripmate.ai',
          featured: form.elements.featured.checked,
          images: raw.imageUrl ? [raw.imageUrl.trim()] : [],
          rooms: !editing && raw.roomName ? [{ name: raw.roomName.trim(), maxOccupancy: 2, totalRooms: Number(raw.roomCount || 6), availableRooms: Number(raw.roomCount || 6), pricePerNight: Number(raw.pricePerNight), facilities: 'WiFi, AC', bedType: 'Double', sizeSqm: 24 }] : []
        };
        try {
          if (editing) {
            await api('/admin/stays/' + editing.id, { method: 'PUT', body: JSON.stringify(payload) });
            editingStayId = null;
            toastMessage('Stay updated.');
          } else {
            const created = await api('/admin/stays', { method: 'POST', body: JSON.stringify(payload) });
            await api('/admin/stays/' + created.id + '/status', { method: 'PATCH', body: JSON.stringify({ status: 'APPROVED' }) });
            toastMessage('Stay added and approved.');
          }
          await loadListings();
        } catch (error) { toastMessage(error.message); }
      });
      document.getElementById('cancelStayEdit')?.addEventListener('click', () => { editingStayId = null; loadListings(); });
    } catch (error) { container.innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
  }

  async function loadRoomsPanel(stayId, stayName) {
    const panel = document.getElementById('adminStayRoomsPanel');
    if (!panel) return;
    try {
      const roomList = await api('/admin/stays/' + stayId + '/rooms');
      panel.innerHTML = `<div class="result-panel"><h3>Rooms for ${escapeHtml(stayName)}</h3>
        <form class="admin-form" id="addRoomForm" style="margin-top:10px">
          <label class="form-label">Room name<input name="name" required placeholder="Deluxe Room"></label>
          <label class="form-label">Max occupancy<input name="maxOccupancy" type="number" min="1" value="2" required></label>
          <label class="form-label">Total rooms<input name="totalRooms" type="number" min="1" value="5" required></label>
          <label class="form-label">Available rooms<input name="availableRooms" type="number" min="0" value="5" required></label>
          <label class="form-label">Price / night (₹)<input name="pricePerNight" type="number" min="0" value="3000" required></label>
          <label class="form-label">Bed type<input name="bedType" value="King"></label>
          <label class="form-label full">Facilities<input name="facilities" value="AC, WiFi, Breakfast"></label>
          <div class="form-actions"><button type="submit" class="button button-green">Add room type</button></div>
        </form>
        <div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Name</th><th>Guests</th><th>Rooms</th><th>Price</th><th>Action</th></tr></thead><tbody>${roomList.map(r => `<tr><td>${escapeHtml(r.name)}</td><td>${r.maxOccupancy}</td><td>${r.availableRooms}/${r.totalRooms}</td><td>${money(r.pricePerNight)}</td><td><button type="button" class="small-action danger" data-room-delete="${r.id}" data-stay-id="${stayId}" data-stay-name="${escapeHtml(stayName)}">Delete</button></td></tr>`).join('')}</tbody></table></div></div>`;
      document.getElementById('addRoomForm').addEventListener('submit', async event => {
        event.preventDefault();
        const raw = Object.fromEntries(new FormData(event.currentTarget));
        try {
          await api('/admin/stays/' + stayId + '/rooms', { method: 'POST', body: JSON.stringify({ name: raw.name.trim(), maxOccupancy: Number(raw.maxOccupancy), totalRooms: Number(raw.totalRooms), availableRooms: Number(raw.availableRooms), pricePerNight: Number(raw.pricePerNight), bedType: raw.bedType, facilities: raw.facilities, sizeSqm: 26 }) });
          toastMessage('Room added.');
          await loadRoomsPanel(stayId, stayName);
        } catch (error) { toastMessage(error.message); }
      });
    } catch (error) { panel.innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
  }

  async function loadBookings() {
    try {
      const rows = await api('/admin/stays/bookings');
      container.innerHTML = rows.length ? `<div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Code</th><th>Traveler</th><th>Stay / Room</th><th>Dates</th><th>Total</th><th>Status</th><th>Action</th></tr></thead><tbody>${rows.map(b => `<tr>
        <td><strong>${escapeHtml(b.bookingCode)}</strong></td>
        <td>${escapeHtml(b.userName || b.guestName)}<br><small>${escapeHtml(b.userEmail || '')}</small></td>
        <td>${escapeHtml(b.stayName)}<br><small>${escapeHtml(b.roomName)} · ${b.rooms} rm · ${b.guests} guest</small></td>
        <td>${escapeHtml(b.checkIn)} → ${escapeHtml(b.checkOut)}</td>
        <td>${money(b.totalPrice)}</td>
        <td><span class="status ${b.status==='CONFIRMED'?'':'disabled'}">${escapeHtml(b.status)}</span></td>
        <td>${b.status==='CONFIRMED' ? `<button type="button" class="small-action danger" data-booking-status="CANCELLED" data-id="${b.id}">Cancel</button>` : `<button type="button" class="small-action" data-booking-status="CONFIRMED" data-id="${b.id}">Re-confirm</button>`}</td>
      </tr>`).join('')}</tbody></table></div>` : '<div class="empty-state">No guest stay bookings yet.</div>';
    } catch (error) { container.innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`; }
  }

  appView.querySelectorAll('[data-stay-tab]').forEach(btn => btn.addEventListener('click', () => {
    activeTab = btn.dataset.stayTab;
    appView.querySelectorAll('[data-stay-tab]').forEach(b => b.classList.toggle('active', b === btn));
    if (activeTab === 'listings') loadListings(); else loadBookings();
  }));
  container.addEventListener('click', async event => {
    const stayBtn = event.target.closest('[data-stay-action]');
    if (stayBtn) {
      const { stayAction, id, status, name } = stayBtn.dataset;
      try {
        if (stayAction === 'edit') { editingStayId = Number(id); await loadListings(); }
        if (stayAction === 'rooms') await loadRoomsPanel(Number(id), name);
        if (stayAction === 'status') { await api('/admin/stays/' + id + '/status', { method: 'PATCH', body: JSON.stringify({ status }) }); await loadListings(); }
        if (stayAction === 'delete' && confirm('Delete this stay, its rooms, and bookings?')) { await api('/admin/stays/' + id, { method: 'DELETE' }); await loadListings(); }
      } catch (error) { toastMessage(error.message); }
      return;
    }
    const delRoom = event.target.closest('[data-room-delete]');
    if (delRoom && confirm('Delete this room type?')) {
      try { await api('/admin/stays/rooms/' + delRoom.dataset.roomDelete, { method: 'DELETE' }); await loadRoomsPanel(Number(delRoom.dataset.stayId), delRoom.dataset.stayName); }
      catch (error) { toastMessage(error.message); }
      return;
    }
    const bookingBtn = event.target.closest('[data-booking-status]');
    if (bookingBtn) {
      try { await api('/admin/stays/bookings/' + bookingBtn.dataset.id + '/status', { method: 'PATCH', body: JSON.stringify({ status: bookingBtn.dataset.bookingStatus }) }); await loadBookings(); }
      catch (error) { toastMessage(error.message); }
    }
  });
  await loadListings();
}

async function openSharedTrip(code) {
  state.page = 'shared';
  homeView.hidden = true;
  appView.hidden = false;
  appView.innerHTML = `${pageHeading('A TRIPMATE PLAN, SHARED WITH YOU', 'A good trip is <em>better together.</em>', 'Here is the itinerary your travel companion put together.')}<div id="sharedPlan"><div class="loading-line">Opening the shared plan...</div></div>`;
  try {
    const plan = await api(`/trips/shared/${encodeURIComponent(code)}`);
    renderPlanResult(plan, document.getElementById('sharedPlan'), false);
  } catch (error) {
    document.getElementById('sharedPlan').innerHTML = `<div class="result-panel">${escapeHtml(error.message)}</div>`;
  }
}

document.addEventListener('click', async event => {
  const pageLink = event.target.closest('[data-page]');
  if (pageLink) { event.preventDefault(); pageLink.closest('.detail-shell')?.remove(); setPage(pageLink.dataset.page); return; }
  const action = event.target.closest('[data-action]');
  if (action) {
    const { action: name, id, code } = action.dataset;
    if (name === 'open-login') openAuth('login');
    if (name === 'save-destination') { event.stopPropagation(); await saveDestination(Number(id)); }
    if (name === 'save-stay') { event.stopPropagation(); await toggleStayWishlist(Number(id)); }
    if (name === 'open-stay') { event.stopPropagation(); await openStay(Number(id)); }
    if (name === 'cancel-booking') {
      if (confirm('Cancel this booking? Room availability will be released.')) {
        try { await api(`/bookings/${id}/cancel`, { method: 'POST' }); toastMessage('Booking cancelled.'); renderBookings(); }
        catch (error) { toastMessage(error.message); }
      }
    }
    if (name === 'save-trip') await saveTrip();
    if (name === 'update-trip') await updateTrip();
    if (name === 'delete-trip') await deleteTrip(Number(id));
    if (name === 'edit-trip') {
      state.tripToEdit = { id: Number(id), destination: action.dataset.destination, days: Number(action.dataset.days), travelers: Number(action.dataset.travelers), budget: Number(action.dataset.budget), startDate: action.dataset.startDate };
      setPage('planner');
    }
    if (name === 'share-trip') await copyShare(code);
    if (name === 'copy-plan') await copyCurrentPlan();
    if (name === 'logout') await signOut();
    if (name === 'open-attractions') { document.querySelector('.detail-shell')?.remove(); setPage('attractions'); }
    if (name === 'place-weather') {
      const detail = document.getElementById('detailWeather');
      try { const result = await api(`/weather?destination=${encodeURIComponent(state.selectedDestination.name)}`); detail.textContent = result.message; }
      catch (error) { detail.textContent = error.message; }
    }
  }
  const card = event.target.closest('[data-detail]');
  if (card && !event.target.closest('[data-action]')) openDestination(card.dataset.detail);
  if (event.target.matches('[data-close-modal]')) closeAuth();
  if (event.target.classList.contains('detail-shell') || event.target.closest('.detail-close')) event.target.closest('.detail-shell')?.remove();
});

document.querySelectorAll('[data-auth-mode]').forEach(button => button.addEventListener('click', () => setAuthMode(button.dataset.authMode)));
document.querySelectorAll('[data-close-modal]').forEach(button => button.addEventListener('click', closeAuth));
authModal.querySelector('#authForm').addEventListener('submit', submitAuth);
document.querySelector('#accountButton').addEventListener('click', () => state.user
  ? setPage(state.user.role === 'ROLE_ADMIN' ? 'admin/dashboard' : 'user/dashboard')
  : openAuth('login'));
document.querySelector('#footerSignIn').addEventListener('click', () => state.user
  ? setPage(state.user.role === 'ROLE_ADMIN' ? 'admin/dashboard' : 'user/dashboard')
  : openAuth('login'));
document.querySelector('#mobileMenu').addEventListener('click', () => document.querySelector('.main-nav').classList.toggle('open'));
document.querySelector('#heroSearchForm').addEventListener('submit', event => {
  event.preventDefault();
  state.category = 'All';
  setPage('explore');
  setTimeout(() => { const search = document.getElementById('exploreSearch'); if (search) { search.value = document.getElementById('heroSearch').value; refreshExplore(); } }, 0);
});

document.addEventListener('keydown', event => {
  if (event.key === 'Escape') {
    if (authModal.classList.contains('open')) closeAuth();
    else document.querySelector('.detail-shell')?.remove();
  }
});
window.addEventListener('popstate', () => {
  const path = location.pathname.replace(/^\//, '').replace(/\/$/, '');
  if (path === 'login') { openAuth('login', { fromPopState: true }); return; }
  if (path === 'register') { openAuth('register', { fromPopState: true }); return; }
  if (path === 'admin/login') { openAuth('admin-login', { fromPopState: true }); return; }
  if (authModal.classList.contains('open')) closeAuth(true);
  if (!path) { setPage('home', { fromPopState: true }); return; }
  if (path === 'stays' || path === 'bookings') { setPage(path, { fromPopState: true }); return; }
  if (state.user && path.startsWith('admin/') && state.user.role === 'ROLE_ADMIN') { setPage(path, { fromPopState: true }); return; }
  if (state.user && path === 'user/dashboard') { setPage('user/dashboard', { fromPopState: true }); return; }
  if (state.user && path === 'user/profile') { setPage('profile', { fromPopState: true }); return; }
  setPage('home', { fromPopState: true });
});

async function initialize() {
  try {
    const user = await api('/auth/me');
    if (user.authenticated) {
      state.user = user;
      document.querySelector('#accountButton').innerHTML = `${escapeHtml(user.name.split(' ')[0])} <span>⌄</span>`;
    }
  } catch { /* public browsing stays available */ }
  try {
    state.destinations = await api('/destinations');
    document.querySelector('#featuredDestinations').innerHTML = state.destinations.slice(0, 4).map(destinationCard).join('');
  } catch (error) { document.querySelector('#featuredDestinations').innerHTML = `<div class="empty-state">${escapeHtml(error.message)}</div>`; }
  const sharedCode = new URLSearchParams(location.search).get('share');
  if (sharedCode) await openSharedTrip(sharedCode); else {
    const path = location.pathname.replace(/^\//, '').replace(/\/$/, '');
    if (path === 'admin/login') openAuth('admin-login', { fromPopState: true });
    else if (path === 'register') openAuth('register', { fromPopState: true });
    else if (path === 'login') openAuth('login', { fromPopState: true });
    else if (path === 'stays' || path === 'bookings') setPage(path, { fromPopState: true });
    else if (state.user && (path === 'admin/dashboard' || path.startsWith('admin/'))) {
      if (state.user.role === 'ROLE_ADMIN') setPage(path, { fromPopState: true });
      else setPage('user/dashboard', { fromPopState: true });
    } else if (state.user && (path === 'user/dashboard' || path === 'user/profile')) {
      setPage(path === 'user/profile' ? 'profile' : 'user/dashboard', { fromPopState: true });
    } else if (!state.user && path.startsWith('admin/')) {
      openAuth('admin-login', { fromPopState: true });
    } else if (!state.user && path.startsWith('user/')) {
      openAuth('login', { fromPopState: true });
    }
  }
}
initialize();
