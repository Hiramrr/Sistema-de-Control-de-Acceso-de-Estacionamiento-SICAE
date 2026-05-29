const state = {
  token: localStorage.getItem('sicae.token') || '',
  usuario: JSON.parse(localStorage.getItem('sicae.usuario') || 'null'),
  idUsuario: localStorage.getItem('sicae.idUsuario') || '',
  claveUsuario: localStorage.getItem('sicae.claveUsuario') || '',
  placa: localStorage.getItem('sicae.placa') || '',
  idMovimiento: localStorage.getItem('sicae.idMovimiento') || ''
};

const $ = (selector) => document.querySelector(selector);

function setOutput(data) {
  $('#output').textContent = JSON.stringify(data, null, 2);
}

function saveState() {
  localStorage.setItem('sicae.token', state.token || '');
  localStorage.setItem('sicae.usuario', JSON.stringify(state.usuario || null));
  localStorage.setItem('sicae.idUsuario', state.idUsuario || '');
  localStorage.setItem('sicae.claveUsuario', state.claveUsuario || '');
  localStorage.setItem('sicae.placa', state.placa || '');
  localStorage.setItem('sicae.idMovimiento', state.idMovimiento || '');
}

function refreshStateView() {
  $('#tokenState').textContent = state.token ? `${state.token.slice(0, 22)}...` : 'No disponible';
  $('#activeUserState').textContent = state.usuario?.usuario || 'No disponible';
  $('#activeKeyState').textContent = state.claveUsuario || 'No disponible';
  $('#sessionText').textContent = state.usuario
    ? `${state.usuario.nombreCompleto} · ${state.usuario.rol}`
    : 'Sin sesion iniciada';

  $('#profileUserId').value = state.idUsuario || '';
  $('#vehicleUserId').value = state.idUsuario || '';
  $('#vehicleSearchUserId').value = state.idUsuario || '';
  $('#vehiclePlate').value = state.placa || $('#vehiclePlate').value;
  $('#entryKey').value = state.claveUsuario || '';
  $('#entryPlate').value = state.placa || '';
  $('#exitKey').value = state.claveUsuario || '';
  $('#exitPlate').value = state.placa || '';
  $('#exitMovementId').value = state.idMovimiento || '';
}

async function request(path, options = {}) {
  const headers = new Headers(options.headers || {});
  if (!headers.has('Content-Type') && options.body) {
    headers.set('Content-Type', 'application/json');
  }
  if (state.token && !headers.has('Authorization')) {
    headers.set('Authorization', `Bearer ${state.token}`);
  }

  const response = await fetch(path, { ...options, headers });
  const text = await response.text();
  let data = {};
  try {
    data = text ? JSON.parse(text) : {};
  } catch (_error) {
    data = { raw: text };
  }

  if (!response.ok) {
    data = { error: true, status: response.status, ...data };
    setOutput(data);
    throw new Error(data.mensaje || `HTTP ${response.status}`);
  }

  setOutput(data);
  return data;
}

function formJson(form) {
  const data = Object.fromEntries(new FormData(form).entries());
  for (const [key, value] of Object.entries(data)) {
    if (value === '') {
      data[key] = null;
    } else if (['idRol', 'idTipoUsuario', 'idProgramaEducativo', 'idUsuario', 'idModelo', 'anio', 'idEspacio', 'idMovimiento'].includes(key)) {
      data[key] = Number(value);
    } else if (['tarifaHora'].includes(key)) {
      data[key] = Number(value);
    }
  }
  return data;
}

function randomNumber() {
  return Math.floor(1000 + Math.random() * 9000);
}

function randomPlate() {
  return `UV${Math.floor(100000 + Math.random() * 900000)}`;
}

function isoMinutesAgo(minutes) {
  return new Date(Date.now() - minutes * 60000).toISOString();
}

function setPill(id, ok) {
  const pill = $(id);
  pill.classList.remove('ok', 'bad');
  pill.classList.add(ok ? 'ok' : 'bad');
}

async function checkHealth() {
  const checks = [
    ['#healthAuth', '/auth/actuator/health'],
    ['#healthUsers', '/users/actuator/health'],
    ['#healthVehicles', '/vehicles/actuator/health'],
    ['#healthParking', '/parking/actuator/health']
  ];
  const result = {};
  for (const [id, path] of checks) {
    try {
      const response = await fetch(path);
      const ok = response.ok;
      setPill(id, ok);
      result[path] = ok ? 'UP' : `HTTP ${response.status}`;
    } catch (error) {
      setPill(id, false);
      result[path] = error.message;
    }
  }
  setOutput(result);
}

document.querySelectorAll('.tab').forEach((button) => {
  button.addEventListener('click', () => {
    document.querySelectorAll('.tab').forEach((tab) => tab.classList.remove('active'));
    document.querySelectorAll('.tab-panel').forEach((panel) => panel.classList.remove('active'));
    button.classList.add('active');
    $(`#tab-${button.dataset.tab}`).classList.add('active');
  });
});

$('#loginForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const data = await request('/auth/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(formJson(event.currentTarget))
  });
  state.token = data.token;
  state.usuario = data.usuario;
  state.idUsuario = data.usuario?.idUsuario || '';
  state.claveUsuario = data.usuario?.claveUsuario || '';
  saveState();
  refreshStateView();
});

$('#clearSession').addEventListener('click', () => {
  state.token = '';
  state.usuario = null;
  state.idUsuario = '';
  state.claveUsuario = '';
  state.placa = '';
  state.idMovimiento = '';
  [
    'sicae.token',
    'sicae.usuario',
    'sicae.idUsuario',
    'sicae.claveUsuario',
    'sicae.placa',
    'sicae.idMovimiento'
  ].forEach((key) => localStorage.removeItem(key));
  refreshStateView();
  setOutput({ mensaje: 'Sesion local limpiada' });
});

$('#randomUser').addEventListener('click', () => {
  const n = randomNumber();
  const form = $('#userForm');
  form.usuario.value = `jlopez${n}`;
  form.correo.value = `jlopez${n}@sicae.local`;
});

$('#userForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const data = await request('/users/api/users', {
    method: 'POST',
    body: JSON.stringify(formJson(event.currentTarget))
  });
  state.idUsuario = data.usuario?.idUsuario || state.idUsuario;
  state.claveUsuario = data.usuario?.claveUsuario || state.claveUsuario;
  saveState();
  refreshStateView();
});

$('#profileForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const idUsuario = event.currentTarget.idUsuario.value;
  await request(`/users/api/users/${idUsuario}`);
});

$('#randomPlate').addEventListener('click', () => {
  state.placa = randomPlate();
  saveState();
  refreshStateView();
});

$('#vehicleForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const data = await request('/vehicles/api/vehicles', {
    method: 'POST',
    body: JSON.stringify(formJson(event.currentTarget))
  });
  state.placa = data.vehiculo?.placa || event.currentTarget.placa.value;
  saveState();
  refreshStateView();
});

$('#vehicleSearchForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const idUsuario = event.currentTarget.idUsuario.value;
  await request(`/vehicles/api/vehicles?idUsuario=${encodeURIComponent(idUsuario)}`);
});

$('#setEntryTime').addEventListener('click', () => {
  $('#entryTime').value = isoMinutesAgo(90);
});

$('#setExitTime').addEventListener('click', () => {
  $('#exitTime').value = new Date().toISOString();
});

$('#entryForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const data = await request('/parking/api/parking/movements/entry', {
    method: 'POST',
    body: JSON.stringify(formJson(event.currentTarget))
  });
  state.idMovimiento = data.movimiento?.idMovimiento || state.idMovimiento;
  saveState();
  refreshStateView();
});

$('#exitForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const body = formJson(form);
  const idMovimiento = body.idMovimiento;
  delete body.idMovimiento;
  await request(`/parking/api/parking/movements/${idMovimiento}/exit`, {
    method: 'PATCH',
    body: JSON.stringify(body)
  });
});

$('#loadSpaces').addEventListener('click', async () => {
  await request('/parking/api/parking/spaces');
});

$('#loadHistory').addEventListener('click', async () => {
  const query = state.claveUsuario ? `?claveUsuario=${encodeURIComponent(state.claveUsuario)}` : '';
  await request(`/parking/api/parking/movements${query}`);
});

$('#checkHealth').addEventListener('click', checkHealth);

$('#copyOutput').addEventListener('click', async () => {
  await navigator.clipboard.writeText($('#output').textContent);
});

window.addEventListener('unhandledrejection', (event) => {
  setOutput({ error: true, mensaje: event.reason?.message || 'Error inesperado' });
});

$('#randomUser').click();
if (!state.placa) {
  state.placa = randomPlate();
}
$('#entryTime').value = isoMinutesAgo(90);
$('#exitTime').value = new Date().toISOString();
saveState();
refreshStateView();
checkHealth();
