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
function setPage(page) {
  state.page = page;
  if (page === 'login') { openAuth('login'); history.replaceState({}, '', '/login'); return; }
  if (page === 'register') { openAuth('register'); history.replaceState({}, '', '/register'); return; }
  if (page === 'admin/login') { openAuth('admin-login'); history.replaceState({}, '', '/admin/login'); return; }
  if (page === 'admin/dashboard') {
    history.replaceState({}, '', '/admin/dashboard');
  } else if (page === 'user/dashboard') {
    history.replaceState({}, '', '/user/dashboard');
  } else if (page.startsWith('admin/')) {
    history.replaceState({}, '', '/' + page);
  }
  document.querySelectorAll('.nav-link').forEach(link => link.classList.toggle('active', link.dataset.page === page));
  document.querySelector('.main-nav').classList.remove('open');
  if (page === 'admin/dashboard') return renderAdminDashboard();
  if (page === 'admin/users') return renderAdminUsers();
  if (page === 'admin/destinations') return renderAdminDestinations();
  if (page === 'admin/attractions') return renderAdminAttractions();
  if (page === 'admin/trips') return renderAdminTrips();
  if (page === 'admin/reviews') return renderAdminReviews();
  if (page === 'user/dashboard') return renderUserDashboard();
  if (page === 'home') {
    homeView.hidden = false;
    appView.hidden = true;
    window.scrollTo({ top: 0, behavior: 'smooth' });
    return;
  }
  homeView.hidden = true;
  appView.hidden = false;
  window.scrollTo({ top: 0, behavior: 'smooth' });
  renderPage(page);
}
async function renderPage(page) {
  appView.innerHTML = '<div class="loading-line">Putting the details together...</div>';
  if (['explore', 'planner', 'attractions', 'checklist', 'dashboard'].includes(page) && !state.destinations.length) await loadDestinations();
  if (page === 'explore') return renderExplore();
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

function openAuth(mode = 'login') {
  setAuthMode(mode);
  authModal.classList.add('open');
  authModal.setAttribute('aria-hidden', 'false');
  authModal.querySelector('input[name="email"]').focus();
}
function closeAuth() { authModal.classList.remove('open'); authModal.setAttribute('aria-hidden', 'true'); }
function setAuthMode(mode) {
  state.authMode = mode;
  const register = mode === 'register';
  document.getElementById('authTitle').innerHTML = register ? 'Make it <em>official.</em>' : 'Welcome <em>back.</em>';
  document.getElementById('authSubtitle').textContent = register ? 'A free account keeps your trip ideas together.' : 'Sign in to keep your trips close.';
  document.getElementById('authSubmitText').textContent = register ? 'Create account' : 'Sign in';
  const name = document.querySelector('#nameField');
  name.hidden = !register;
  name.querySelector('input').required = register;
  const admin = mode === 'admin-login';
  const confirm = document.querySelector('#confirmPasswordField');
  confirm.hidden = !register;
  confirm.querySelector('input').required = register;
  document.querySelector('.auth-tabs').hidden = admin;
  if (admin) {
    document.getElementById('authTitle').innerHTML = 'Admin <em>login.</em>';
    document.getElementById('authSubtitle').textContent = 'Restricted access for TripMate AI administrators.';
    document.getElementById('authSubmitText').textContent = 'Open admin dashboard';
  }
  document.querySelector('#authForm input[name="password"]').autocomplete = register ? 'new-password' : 'current-password';
  document.querySelectorAll('[data-auth-mode]').forEach(tab => tab.classList.toggle('active', tab.dataset.authMode === mode));
  document.getElementById('authError').textContent = '';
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
    closeAuth();
    document.getElementById('accountButton').innerHTML = `${escapeHtml(state.user.name.split(' ')[0])} <span>⌄</span>`;
    toastMessage(state.authMode === 'register' ? 'Your account is ready. Let’s plan something.' : 'Welcome back.');
    if (state.user.redirect) setPage(state.user.redirect.replace(/^\//, ''));
    else if (['trips','wishlist','profile','dashboard'].includes(state.page)) renderPage(state.page);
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
  const nav = [['admin/dashboard','Overview'],['admin/users','Users'],['admin/destinations','Destinations'],['admin/attractions','Attractions'],['admin/trips','Trips'],['admin/reviews','Reviews']];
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
  appView.innerHTML = adminShell('admin/users','<div class="section-heading"><div><div class="eyebrow">ACCOUNT CONTROL</div><h1 style="font-size:34px;margin-top:8px">User <em>management.</em></h1></div></div><div id="adminUsersContent"><div class="loading-line">Loading accounts...</div></div>');
  async function load(query = '') {
    const users = await api('/admin/users' + (query ? '?q=' + encodeURIComponent(query) : ''));
    document.getElementById('adminUsersContent').innerHTML = `<div class="admin-toolbar"><input class="control-input" id="adminUserSearch" placeholder="Search name or email" value="${escapeHtml(query)}"><button class="small-action" id="adminUserSearchButton">Search</button></div><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Joined</th><th>Actions</th></tr></thead><tbody>${users.map(user => `<tr><td>${escapeHtml(user.name)}</td><td>${escapeHtml(user.email)}</td><td>${escapeHtml(user.role.replace('ROLE_', ''))}</td><td><span class="status ${user.accountStatus ? '' : 'disabled'}">${user.accountStatus ? 'Active' : 'Disabled'}</span></td><td>${escapeHtml(String(user.createdAt || '').slice(0,10))}</td><td>${user.role === 'ROLE_ADMIN' ? 'Protected' : `<button class="small-action" data-admin-action="status" data-id="${user.id}" data-active="${!user.accountStatus}">${user.accountStatus ? 'Disable' : 'Activate'}</button> <button class="small-action danger" data-admin-action="delete-user" data-id="${user.id}">Delete</button>`}</td></tr>`).join('')}</tbody></table></div>`;
  }
  await load();
  appView.addEventListener('click', async event => {
    if (event.target.id === 'adminUserSearchButton') await load(document.getElementById('adminUserSearch').value);
    const action = event.target.closest('[data-admin-action]');
    if (!action) return;
    if (action.dataset.adminAction === 'status') await api('/admin/users/' + action.dataset.id + '/status', {method:'PATCH', body:JSON.stringify({active:action.dataset.active === 'true'})});
    if (action.dataset.adminAction === 'delete-user' && confirm('Delete this user and their private activity?')) await api('/admin/users/' + action.dataset.id, {method:'DELETE'});
    await load(document.getElementById('adminUserSearch')?.value || '');
  }, {once:true});
}
async function renderAdminDestinations() {
  appView.innerHTML = adminShell('admin/destinations','<div class="section-heading"><div><div class="eyebrow">CATALOG CONTROL</div><h1 style="font-size:34px;margin-top:8px">Destination <em>management.</em></h1></div></div><div id="adminDestinationContent"><div class="loading-line">Loading destinations...</div></div>');
  async function load() {
    const places = await api('/destinations');
    document.getElementById('adminDestinationContent').innerHTML = `<form class="admin-form" id="destinationAdminForm"><label class="form-label">Name<input name="name" required></label><label class="form-label">Region<input name="region" required></label><label class="form-label">Category<input name="category" required></label><label class="form-label">Best time<input name="bestTime" required></label><label class="form-label">Estimated cost<input name="estimatedCost" type="number" min="0" required></label><label class="form-label">Rating<input name="rating" type="number" min="0" max="5" step="0.1" value="4.5" required></label><label class="form-label full">Description<input name="description" required></label><label class="form-label full">Image URL<input name="imageUrl" type="url" required></label><label class="form-label full">Attractions<input name="attractions" required></label><label class="form-label"><input type="checkbox" name="hiddenGem"> Hidden gem</label><div class="form-actions"><button class="button button-green" type="submit">Add destination</button></div></form><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Name</th><th>Region</th><th>Category</th><th>Est. cost</th><th>Actions</th></tr></thead><tbody>${places.map(place => `<tr><td>${escapeHtml(place.name)}</td><td>${escapeHtml(place.region)}</td><td>${escapeHtml(place.category)}</td><td>${money(place.estimatedCost)}</td><td><button class="small-action danger" data-admin-action="delete-destination" data-id="${place.id}">Delete</button></td></tr>`).join('')}</tbody></table></div>`;
    document.getElementById('destinationAdminForm').addEventListener('submit', async event => {
      event.preventDefault(); const form = event.currentTarget; const raw = Object.fromEntries(new FormData(form));
      raw.estimatedCost = Number(raw.estimatedCost); raw.rating = Number(raw.rating); raw.hiddenGem = form.elements.hiddenGem.checked;
      await api('/admin/destinations', {method:'POST', body:JSON.stringify(raw)}); toastMessage('Destination added.'); load();
    });
  }
  await load();
  appView.addEventListener('click', async event => { const action = event.target.closest('[data-admin-action="delete-destination"]'); if(action && confirm('Delete this destination?')) { await api('/admin/destinations/'+action.dataset.id,{method:'DELETE'}); load(); } }, {once:true});
}
async function renderAdminAttractions() {
  appView.innerHTML = adminShell('admin/attractions','<div class="section-heading"><div><div class="eyebrow">PLACE DETAILS</div><h1 style="font-size:34px;margin-top:8px">Attraction <em>management.</em></h1></div></div><div id="adminAttractionContent"><div class="loading-line">Loading attractions...</div></div>');
  const places = await api('/destinations'); const items = await api('/admin/attractions');
  document.getElementById('adminAttractionContent').innerHTML = `<form class="admin-form" id="attractionAdminForm"><label class="form-label">Destination<select name="destinationId" required>${places.map(place => `<option value="${place.id}">${escapeHtml(place.name)}</option>`).join('')}</select></label><label class="form-label">Name<input name="name" required></label><label class="form-label">Entry fee<input name="entryFee" type="number" min="0" value="0" required></label><label class="form-label">Visit minutes<input name="estimatedMinutes" type="number" min="1" value="60" required></label><label class="form-label full">Description<input name="description" required></label><label class="form-label">Image URL<input name="imageUrl" type="url"></label><label class="form-label">Location<input name="location"></label><div class="form-actions"><button class="button button-green" type="submit">Add attraction</button></div></form><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Destination</th><th>Name</th><th>Fee</th><th>Minutes</th><th>Action</th></tr></thead><tbody>${items.map(item => `<tr><td>${escapeHtml(item.destinationName)}</td><td>${escapeHtml(item.name)}</td><td>${money(item.entryFee)}</td><td>${item.estimatedMinutes}</td><td><button class="small-action danger" data-admin-action="delete-attraction" data-id="${item.id}">Delete</button></td></tr>`).join('')}</tbody></table></div>`;
  document.getElementById('attractionAdminForm').addEventListener('submit', async event => { event.preventDefault(); const form=event.currentTarget; const raw=Object.fromEntries(new FormData(form)); raw.destinationId=Number(raw.destinationId); raw.entryFee=Number(raw.entryFee); raw.estimatedMinutes=Number(raw.estimatedMinutes); await api('/admin/attractions',{method:'POST',body:JSON.stringify(raw)}); toastMessage('Attraction added.'); renderAdminAttractions(); });
  appView.addEventListener('click', async event => { const action=event.target.closest('[data-admin-action="delete-attraction"]'); if(action && confirm('Delete this attraction?')) { await api('/admin/attractions/'+action.dataset.id,{method:'DELETE'}); renderAdminAttractions(); } }, {once:true});
}
async function renderAdminTrips() { appView.innerHTML=adminShell('admin/trips','<div class="section-heading"><div><div class="eyebrow">PLANNING ACTIVITY</div><h1 style="font-size:34px;margin-top:8px">Trip <em>management.</em></h1></div></div><div id="adminTripsContent"></div>'); const trips=await api('/admin/trips'); document.getElementById('adminTripsContent').innerHTML=`<div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Traveler</th><th>Destination</th><th>Days</th><th>Travelers</th><th>Est. cost</th><th>Date</th></tr></thead><tbody>${trips.map(trip=>`<tr><td>${escapeHtml(trip.ownerName)}<br><small>${escapeHtml(trip.ownerEmail)}</small></td><td>${escapeHtml(trip.destination)}</td><td>${trip.days}</td><td>${trip.travelers}</td><td>${money(trip.estimatedCost)}</td><td>${trip.startDate || '-'}</td></tr>`).join('')}</tbody></table></div>`; }
async function renderAdminReviews() { appView.innerHTML=adminShell('admin/reviews','<div class="section-heading"><div><div class="eyebrow">COMMUNITY FEEDBACK</div><h1 style="font-size:34px;margin-top:8px">Review <em>moderation.</em></h1></div></div><div id="adminReviewsContent"></div>'); async function load(){const items=await api('/admin/reviews'); document.getElementById('adminReviewsContent').innerHTML=`<div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>User</th><th>Place</th><th>Rating</th><th>Comment</th><th>Status</th><th>Action</th></tr></thead><tbody>${items.map(review=>`<tr><td>${escapeHtml(review.userName)}</td><td>${escapeHtml(review.destination)}</td><td>${'★'.repeat(review.rating)}</td><td>${escapeHtml(review.comment)}</td><td><span class="status ${review.visible?'':'disabled'}">${review.visible?'Visible':'Hidden'}</span></td><td><button class="small-action" data-admin-action="toggle-review" data-id="${review.id}" data-active="${!review.visible}">${review.visible?'Hide':'Show'}</button> <button class="small-action danger" data-admin-action="delete-review" data-id="${review.id}">Delete</button></td></tr>`).join('')}</tbody></table></div>`;} await load(); appView.addEventListener('click',async event=>{const action=event.target.closest('[data-admin-action]'); if(!action)return;if(action.dataset.adminAction==='toggle-review')await api('/admin/reviews/'+action.dataset.id+'/visibility',{method:'PATCH',body:JSON.stringify({active:action.dataset.active==='true'})});if(action.dataset.adminAction==='delete-review'&&confirm('Delete this review?'))await api('/admin/reviews/'+action.dataset.id,{method:'DELETE'});load();},{once:true}); }
async function renderUserDashboard() { if(!state.user || state.user.role !== 'ROLE_USER'){openAuth('login');return;} appView.innerHTML=pageHeading('YOUR TRAVEL DESK',`Welcome, <em>${escapeHtml(state.user.name.split(' ')[0])}.</em>`,'Your next journey is closer than it looks.','<button class="button button-green" data-page="planner">Plan a trip <span>↗</span></button>'); const [trips,wishlist,places]=await Promise.all([api('/trips').catch(()=>[]),api('/wishlist').catch(()=>[]),api('/destinations')]); appView.innerHTML+=`<div class="stat-row"><div class="stat-box"><span>Saved trips</span><strong>${trips.length}</strong></div><div class="stat-box"><span>Wishlist places</span><strong>${wishlist.length}</strong></div><div class="stat-box"><span>Recommended</span><strong>${places.length}</strong></div></div><div class="page-layout"><div><h3 style="font:500 21px var(--serif)">Recent trips</h3>${trips.length?`<div class="trip-list">${trips.slice(0,3).map(trip=>`<article class="trip-item"><div><h3>${escapeHtml(trip.destination)}</h3><p>${trip.days} days · est. ${money(trip.estimatedCost)}</p></div><button class="small-action" data-page="trips">View</button></article>`).join('')}</div>`:'<p class="form-hint">No saved trips yet. Your first itinerary can start below.</p>'}</div><aside class="side-panel"><div class="eyebrow">QUICK ACTIONS</div><h3>Keep moving.</h3><p>Find a place, estimate a budget, or ask the travel assistant.</p><div class="form-actions"><button class="small-action" data-page="explore">Explore</button><button class="small-action" data-page="budget">Budget</button><button class="small-action" data-page="assistant">Ask</button></div></aside></div><section class="section-block" style="padding-top:55px"><div class="section-heading"><div><div class="eyebrow">PICKED FOR YOU</div><h2>Recommended <em>places.</em></h2></div></div><div class="app-destination-grid">${places.slice(0,3).map(destinationCard).join('')}</div></section>`; }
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
authModal.querySelector('.auth-panel').addEventListener('click', event => event.stopPropagation());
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
document.querySelectorAll('[data-auth-mode]').forEach(button => button.addEventListener('click', () => setAuthMode(button.dataset.authMode)));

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
    if (path === 'admin/login') openAuth('admin-login');
    else if (path === 'register') openAuth('register');
    else if (path === 'login') openAuth('login');
    else if (state.user && (path === 'admin/dashboard' || path.startsWith('admin/'))) {
      if (state.user.role === 'ROLE_ADMIN') setPage(path);
      else setPage('user/dashboard');
    } else if (state.user && (path === 'user/dashboard' || path === 'user/profile')) {
      setPage(path === 'user/profile' ? 'profile' : 'user/dashboard');
    } else if (!state.user && path.startsWith('admin/')) {
      openAuth('admin-login');
    } else if (!state.user && path.startsWith('user/')) {
      openAuth('login');
    }
  }
}
initialize();
