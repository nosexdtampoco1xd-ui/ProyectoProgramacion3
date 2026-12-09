/**
 * Lógica de la aplicación Inventario Web & Punto de Venta (POS)
 */

document.addEventListener('DOMContentLoaded', () => {
  initNavigation();
  checkConnection();
  loadPOSProducts();
  loadEmployeesDropdowns();
  loadCategoriesDropdown();
  loadProductsTable();
  loadHistory();
  loadCatalogos();

  setInterval(checkConnection, 15000);
});

/* ===================================================================
 * 1. NAVEGACIÓN ENTRE VISTAS
 * =================================================================== */
function initNavigation() {
  const navItems = document.querySelectorAll('.nav-item');
  const panes = document.querySelectorAll('.tab-pane');
  const pageTitle = document.getElementById('page-title');

  navItems.forEach(item => {
    item.addEventListener('click', () => {
      navItems.forEach(n => n.classList.remove('active'));
      panes.forEach(p => p.classList.remove('active'));

      item.classList.add('active');
      const targetId = item.getAttribute('data-target');
      document.getElementById(targetId).classList.add('active');
      pageTitle.textContent = item.querySelector('span:last-child').textContent;

      if (targetId === 'tab-pos') loadPOSProducts();
      if (targetId === 'tab-productos') loadProductsTable();
      if (targetId === 'tab-compras') loadPurchases();
      if (targetId === 'tab-historial') loadHistory();
      if (targetId === 'tab-catalogos') loadCatalogos();
    });
  });
}

/* ===================================================================
 * 2. ESTADO DEL SERVIDOR
 * =================================================================== */
async function checkConnection() {
  const isOnline = await api.checkServer();
  const indicator = document.getElementById('status-indicator');
  const text = document.getElementById('status-text');

  if (isOnline) {
    indicator.className = 'status-indicator status-online';
    text.textContent = 'Backend Conectado (8081)';
  } else {
    indicator.className = 'status-indicator status-offline';
    text.textContent = 'Backend Desconectado';
  }
}

/* ===================================================================
 * 3. PUNTO DE VENTA (POS) Y CARRITO
 * =================================================================== */
let posProductsCache = [];
let cart = []; // { idProducto, nombre, precioVenta, stock, cantidad }

async function loadPOSProducts() {
  try {
    const products = await api.get('/productos/habilitados');
    posProductsCache = products;
    renderPOSGrid(products);
  } catch (error) {
    console.error('Error cargando productos para POS:', error);
  }
}

function renderPOSGrid(products) {
  const grid = document.getElementById('pos-grid');
  grid.innerHTML = '';

  if (products.length === 0) {
    grid.innerHTML = `<div style="grid-column: 1/-1; text-align: center; color: var(--gray-500); padding: 2rem;">No hay productos disponibles para venta.</div>`;
    return;
  }

  products.forEach(p => {
    const isOutOfStock = p.stock <= 0;
    const card = document.createElement('div');
    card.className = 'product-pos-card';
    if (isOutOfStock) card.style.opacity = '0.5';

    const stockBadge = p.stock <= 5 
      ? `<span class="badge badge-red">Stock: ${p.stock}</span>` 
      : `<span class="badge badge-green">Stock: ${p.stock}</span>`;

    card.innerHTML = `
      <div>
        <div class="product-pos-title">${p.nombre}</div>
        <div class="product-pos-category">${p.categoria?.descripcion || 'General'}</div>
        <div style="font-size: 0.7rem; color: var(--gray-500); margin-bottom: 0.25rem;">Cod: ${p.codigoBarras}</div>
      </div>
      <div>
        <div class="product-pos-price">$${p.precioVenta?.toFixed(2)}</div>
        <div class="product-pos-stock">${stockBadge}</div>
      </div>
    `;

    if (!isOutOfStock) {
      card.onclick = () => addToCart(p);
    }
    grid.appendChild(card);
  });
}

function filterPOSProducts() {
  const query = document.getElementById('pos-search-input').value.toLowerCase().trim();
  const filtered = posProductsCache.filter(p => 
    p.nombre.toLowerCase().includes(query) || 
    p.codigoBarras.toLowerCase().includes(query)
  );
  renderPOSGrid(filtered);
}

// Búsqueda instantánea con enter en lector de código de barras
document.addEventListener('keydown', (e) => {
  const barcodeInput = document.getElementById('pos-barcode-input');
  if (e.target === barcodeInput && e.key === 'Enter') {
    e.preventDefault();
    const barcode = barcodeInput.value.trim();
    if (!barcode) return;

    const found = posProductsCache.find(p => p.codigoBarras === barcode);
    if (found) {
      addToCart(found);
      barcodeInput.value = '';
    } else {
      showToast(`No se encontró producto con código: ${barcode}`, 'error');
    }
  }
});

function addToCart(product) {
  const existing = cart.find(item => item.idProducto === product.idProducto);

  if (existing) {
    if (existing.cantidad + 1 > product.stock) {
      showToast(`Stock máximo alcanzado para ${product.nombre} (${product.stock} disp.)`, 'error');
      return;
    }
    existing.cantidad++;
  } else {
    if (product.stock < 1) {
      showToast(`No hay existencias de ${product.nombre}`, 'error');
      return;
    }
    cart.push({
      idProducto: product.idProducto,
      nombre: product.nombre,
      precioVenta: product.precioVenta,
      stock: product.stock,
      cantidad: 1
    });
  }

  renderCart();
}

function changeCartQty(idProducto, delta) {
  const item = cart.find(i => i.idProducto === idProducto);
  if (!item) return;

  const newQty = item.cantidad + delta;
  if (newQty <= 0) {
    cart = cart.filter(i => i.idProducto !== idProducto);
  } else if (newQty > item.stock) {
    showToast(`Stock máximo: ${item.stock} unidades`, 'error');
    return;
  } else {
    item.cantidad = newQty;
  }

  renderCart();
}

function removeFromCart(idProducto) {
  cart = cart.filter(i => i.idProducto !== idProducto);
  renderCart();
}

function clearCart() {
  cart = [];
  renderCart();
}

function renderCart() {
  const container = document.getElementById('pos-ticket-items');
  const countBadge = document.getElementById('pos-ticket-count');
  const totalElem = document.getElementById('pos-ticket-total');

  container.innerHTML = '';
  let total = 0;
  let count = 0;

  if (cart.length === 0) {
    container.innerHTML = `<div style="text-align:center; color: var(--gray-500); margin-top: 3rem;">El carrito está vacío.<br>Haz clic en los productos para agregarlos.</div>`;
    totalElem.textContent = '$0.00';
    countBadge.textContent = '0 items';
    return;
  }

  cart.forEach(item => {
    const subtotal = item.precioVenta * item.cantidad;
    total += subtotal;
    count += item.cantidad;

    const div = document.createElement('div');
    div.className = 'ticket-item';
    div.innerHTML = `
      <div class="ticket-item-info">
        <h5>${item.nombre}</h5>
        <span>$${item.precioVenta.toFixed(2)} c/u &bull; Sub: <strong>$${subtotal.toFixed(2)}</strong></span>
      </div>
      <div class="ticket-item-qty">
        <button class="qty-btn" onclick="changeCartQty(${item.idProducto}, -1)">-</button>
        <span style="font-weight: 700; font-size: 0.9rem; min-width: 20px; text-align: center;">${item.cantidad}</span>
        <button class="qty-btn" onclick="changeCartQty(${item.idProducto}, 1)">+</button>
        <button class="btn btn-danger btn-sm" style="padding: 0.2rem 0.4rem; margin-left: 4px;" onclick="removeFromCart(${item.idProducto})">&times;</button>
      </div>
    `;
    container.appendChild(div);
  });

  totalElem.textContent = `$${total.toFixed(2)}`;
  countBadge.textContent = `${count} ${count === 1 ? 'item' : 'items'}`;
}

async function submitSale() {
  if (cart.length === 0) {
    showToast('El ticket de venta está vacío', 'error');
    return;
  }

  const idEmpleado = document.getElementById('pos-empleado-select').value;
  if (!idEmpleado) {
    showToast('Por favor selecciona el empleado que cobra la venta', 'error');
    return;
  }

  const payload = {
    idEmpleado: parseInt(idEmpleado),
    detalles: cart.map(item => ({
      idProducto: item.idProducto,
      cantidad: item.cantidad,
      precioVenta: item.precioVenta
    }))
  };

  try {
    const ventaGuardada = await api.post('/ventas', payload);
    showToast(`¡Venta #${ventaGuardada.idVenta} procesada con éxito!`);

    // Mostrar recibo modal
    showReceiptModal(ventaGuardada);

    // Limpiar carrito y recargar productos
    clearCart();
    loadPOSProducts();
    loadProductsTable();
  } catch (error) {
    showToast('Error al cobrar venta: ' + error.message, 'error');
  }
}

function showReceiptModal(venta) {
  const container = document.getElementById('receipt-content');
  let itemsHtml = '';
  
  venta.detalles.forEach(d => {
    const sub = d.precioVenta * d.cantidad;
    itemsHtml += `
      <tr>
        <td>${d.producto?.nombre} x${d.cantidad}</td>
        <td style="text-align: right;">$${sub.toFixed(2)}</td>
      </tr>
    `;
  });

  container.innerHTML = `
    <div class="ticket-receipt">
      <div style="text-align: center; margin-bottom: 0.75rem;">
        <h3 style="font-size: 1.2rem;">*** TICKET DE VENTA ***</h3>
        <div>SISTEMA DE INVENTARIO Y POS</div>
        <div>Venta No. <strong>#${venta.idVenta}</strong></div>
        <div>Fecha: ${venta.fecha?.replace('T', ' ')}</div>
        <div>Cajero: ${venta.empleado?.nombre}</div>
      </div>
      <hr style="border: 0; border-top: 1px dashed #999; margin: 0.5rem 0;">
      <table style="width: 100%;">
        ${itemsHtml}
      </table>
      <hr style="border: 0; border-top: 1px dashed #999; margin: 0.5rem 0;">
      <div style="display: flex; justify-content: space-between; font-size: 1.15rem; font-weight: bold; margin-top: 0.5rem;">
        <span>TOTAL COBRADO:</span>
        <span>$${venta.total?.toFixed(2)}</span>
      </div>
      <div style="text-align: center; margin-top: 1rem; font-size: 0.8rem;">
        ¡GRACIAS POR SU COMPRA!
      </div>
    </div>
  `;

  document.getElementById('modal-receipt').classList.add('active');
}

/* ===================================================================
 * 4. INVENTARIO Y PRODUCTOS (CRUD)
 * =================================================================== */
let allProductsCache = [];

async function loadProductsTable(filterBajoStock = false) {
  try {
    const endpoint = filterBajoStock ? '/productos/bajo-stock?limite=10' : '/productos';
    const products = await api.get(endpoint);
    allProductsCache = products;
    renderProductsTable(products);
  } catch (error) {
    showToast('Error cargando inventario: ' + error.message, 'error');
  }
}

function renderProductsTable(products) {
  const tbody = document.getElementById('productos-table-body');
  tbody.innerHTML = '';

  if (products.length === 0) {
    tbody.innerHTML = `<tr><td colspan="9" style="text-align:center; color: var(--gray-500);">No se encontraron productos.</td></tr>`;
    return;
  }

  products.forEach(p => {
    const stockBadge = p.stock <= 10 
      ? `<span class="badge badge-red">⚠️ ${p.stock} unids</span>` 
      : `<span class="badge badge-green">${p.stock} unids</span>`;

    const statusBadge = p.habilitado 
      ? `<span class="badge badge-blue">Habilitado</span>` 
      : `<span class="badge badge-gray">Inactivo</span>`;

    const tr = document.createElement('tr');
    tr.innerHTML = `
      <td>#${p.idProducto}</td>
      <td><code>${p.codigoBarras}</code></td>
      <td><strong>${p.nombre}</strong></td>
      <td>${p.categoria?.descripcion || 'Sin categoría'}</td>
      <td>$${p.precioCompra?.toFixed(2)}</td>
      <td><strong style="color: var(--primary);">$${p.precioVenta?.toFixed(2)}</strong></td>
      <td>${stockBadge}</td>
      <td>${statusBadge}</td>
      <td>
        <button class="btn btn-secondary btn-sm" onclick="editProduct(${p.idProducto})">✏️</button>
        <button class="btn btn-secondary btn-sm" title="Alternar Estado" onclick="toggleProduct(${p.idProducto})">🔄</button>
        <button class="btn btn-danger btn-sm" onclick="deleteProduct(${p.idProducto})">🗑️</button>
      </td>
    `;
    tbody.appendChild(tr);
  });
}

function openModalProduct() {
  document.getElementById('prod-id').value = '';
  document.getElementById('prod-form').reset();
  document.getElementById('modal-prod-title').textContent = 'Registrar Nuevo Producto';
  document.getElementById('modal-producto').classList.add('active');
}

function editProduct(id) {
  const p = allProductsCache.find(item => item.idProducto === id);
  if (!p) return;

  document.getElementById('prod-id').value = p.idProducto;
  document.getElementById('prod-nombre').value = p.nombre;
  document.getElementById('prod-codigo').value = p.codigoBarras;
  document.getElementById('prod-categoria').value = p.categoria?.idCategoria || '';
  document.getElementById('prod-precio-compra').value = p.precioCompra;
  document.getElementById('prod-precio-venta').value = p.precioVenta;
  document.getElementById('prod-stock').value = p.stock;
  document.getElementById('prod-habilitado').checked = Boolean(p.habilitado);

  document.getElementById('modal-prod-title').textContent = 'Editar Producto #' + id;
  document.getElementById('modal-producto').classList.add('active');
}

async function saveProduct(e) {
  e.preventDefault();
  const id = document.getElementById('prod-id').value;
  const payload = {
    nombre: document.getElementById('prod-nombre').value.trim(),
    codigoBarras: document.getElementById('prod-codigo').value.trim(),
    idCategoria: parseInt(document.getElementById('prod-categoria').value),
    precioCompra: parseFloat(document.getElementById('prod-precio-compra').value),
    precioVenta: parseFloat(document.getElementById('prod-precio-venta').value),
    stock: parseInt(document.getElementById('prod-stock').value),
    habilitado: document.getElementById('prod-habilitado').checked
  };

  try {
    if (id) {
      await api.put(`/productos/${id}`, payload);
      showToast('Producto actualizado correctamente');
    } else {
      await api.post('/productos', payload);
      showToast('Producto creado exitosamente');
    }
    closeModal('modal-producto');
    loadProductsTable();
    loadPOSProducts();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

async function toggleProduct(id) {
  try {
    const updated = await api.patch(`/productos/${id}/toggle`);
    showToast(`Producto ${updated.habilitado ? 'habilitado' : 'deshabilitado'}`);
    loadProductsTable();
    loadPOSProducts();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

async function deleteProduct(id) {
  if (!confirm(`¿Eliminar producto #${id}?`)) return;
  try {
    await api.delete(`/productos/${id}`);
    showToast('Producto eliminado');
    loadProductsTable();
    loadPOSProducts();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

/* ===================================================================
 * 5. COMPRAS (ABASTECIMIENTO DE ALMACÉN)
 * =================================================================== */
async function loadPurchases() {
  try {
    const purchases = await api.get('/compras');
    const tbody = document.getElementById('compras-table-body');
    tbody.innerHTML = '';

    if (purchases.length === 0) {
      tbody.innerHTML = `<tr><td colspan="6" style="text-align:center; color: var(--gray-500);">No hay compras registradas.</td></tr>`;
      return;
    }

    purchases.forEach(c => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>#${c.idCompra}</td>
        <td>📅 ${c.fecha}</td>
        <td>${c.empleado?.nombre}</td>
        <td><strong>${c.detalles?.length || 0} productos</strong></td>
        <td><strong style="color: var(--primary);">$${c.total?.toFixed(2)}</strong></td>
        <td>
          <button class="btn btn-danger btn-sm" onclick="cancelPurchase(${c.idCompra})">Cancelar</button>
        </td>
      `;
      tbody.appendChild(tr);
    });
  } catch (error) {
    console.error('Error cargando compras:', error);
  }
}

function openModalPurchase() {
  document.getElementById('compra-form').reset();
  const now = new Date().toISOString().slice(0, 10);
  document.getElementById('compra-fecha').value = now;
  document.getElementById('modal-compra').classList.add('active');
}

async function savePurchase(e) {
  e.preventDefault();
  const idProducto = parseInt(document.getElementById('compra-producto').value);
  const precioCompra = parseFloat(document.getElementById('compra-precio').value);
  const cantidad = parseInt(document.getElementById('compra-cantidad').value);
  const idEmpleado = parseInt(document.getElementById('compra-empleado').value);
  const fecha = document.getElementById('compra-fecha').value;

  const payload = {
    fecha: fecha,
    idEmpleado: idEmpleado,
    detalles: [
      {
        idProducto: idProducto,
        precioCompra: precioCompra,
        cantidad: cantidad
      }
    ]
  };

  try {
    await api.post('/compras', payload);
    showToast('Compra registrada e inventario actualizado');
    closeModal('modal-compra');
    loadPurchases();
    loadProductsTable();
    loadPOSProducts();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

async function cancelPurchase(id) {
  if (!confirm(`¿Cancelar compra #${id} y revertir el stock?`)) return;
  try {
    await api.delete(`/compras/${id}`);
    showToast('Compra cancelada y stock revertido');
    loadPurchases();
    loadProductsTable();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

/* ===================================================================
 * 6. HISTORIAL GENERAL DE VENTAS Y COMPRAS
 * =================================================================== */
async function loadHistory() {
  try {
    const [ventas, compras] = await Promise.all([
      api.get('/ventas'),
      api.get('/compras')
    ]);

    const tbodyVentas = document.getElementById('historial-ventas-body');
    tbodyVentas.innerHTML = '';

    ventas.forEach(v => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>#${v.idVenta}</td>
        <td>📅 ${v.fecha ? v.fecha.replace('T', ' ') : 'N/A'}</td>
        <td>${v.empleado?.nombre}</td>
        <td>${v.detalles?.length || 0} artículos</td>
        <td><strong>$${v.total?.toFixed(2)}</strong></td>
        <td>
          <button class="btn btn-secondary btn-sm" onclick='showReceiptModal(${JSON.stringify(v)})'>Ver Ticket</button>
          <button class="btn btn-danger btn-sm" onclick="cancelSale(${v.idVenta})">Cancelar</button>
        </td>
      `;
      tbodyVentas.appendChild(tr);
    });

    const tbodyCompras = document.getElementById('historial-compras-body');
    tbodyCompras.innerHTML = '';
    compras.forEach(c => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>#${c.idCompra}</td>
        <td>📅 ${c.fecha}</td>
        <td>${c.empleado?.nombre}</td>
        <td>${c.detalles?.length || 0} renglones</td>
        <td><strong>$${c.total?.toFixed(2)}</strong></td>
      `;
      tbodyCompras.appendChild(tr);
    });
  } catch (error) {
    console.error('Error cargando historial:', error);
  }
}

async function cancelSale(id) {
  if (!confirm(`¿Cancelar venta #${id} y reponer el stock a almacén?`)) return;
  try {
    await api.delete(`/ventas/${id}`);
    showToast('Venta cancelada y stock repuesto');
    loadHistory();
    loadPOSProducts();
    loadProductsTable();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

/* ===================================================================
 * 7. CATÁLOGOS (CATEGORÍAS Y EMPLEADOS)
 * =================================================================== */
async function loadCatalogos() {
  try {
    const [cats, emps] = await Promise.all([
      api.get('/categorias'),
      api.get('/empleados')
    ]);

    // Categorias
    const tbodyCat = document.getElementById('categorias-table-body');
    tbodyCat.innerHTML = '';
    cats.forEach(c => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>#${c.idCategoria}</td>
        <td><strong>${c.descripcion}</strong></td>
        <td><span class="badge ${c.habilitada ? 'badge-green' : 'badge-gray'}">${c.habilitada ? 'Activa' : 'Inactiva'}</span></td>
        <td>
          <button class="btn btn-secondary btn-sm" onclick="toggleCategory(${c.idCategoria})">🔄 Alternar</button>
          <button class="btn btn-danger btn-sm" onclick="deleteCategory(${c.idCategoria})">🗑️</button>
        </td>
      `;
      tbodyCat.appendChild(tr);
    });

    // Empleados
    const tbodyEmp = document.getElementById('empleados-table-body');
    tbodyEmp.innerHTML = '';
    emps.forEach(e => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>#${e.idEmpleado}</td>
        <td><strong>${e.nombre}</strong></td>
        <td>${e.fechaNacimiento || 'N/A'}</td>
        <td>${e.sexo || 'N/A'}</td>
        <td><button class="btn btn-danger btn-sm" onclick="deleteEmployee(${e.idEmpleado})">🗑️</button></td>
      `;
      tbodyEmp.appendChild(tr);
    });
  } catch (error) {
    console.error('Error cargando catálogos:', error);
  }
}

function openModalCategory() {
  document.getElementById('cat-form').reset();
  document.getElementById('modal-categoria').classList.add('active');
}

async function saveCategory(e) {
  e.preventDefault();
  const payload = {
    descripcion: document.getElementById('cat-desc').value.trim(),
    habilitada: document.getElementById('cat-habilitada').checked
  };

  try {
    await api.post('/categorias', payload);
    showToast('Categoría creada');
    closeModal('modal-categoria');
    loadCatalogos();
    loadCategoriesDropdown();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

async function toggleCategory(id) {
  try {
    await api.patch(`/categorias/${id}/toggle`);
    showToast('Estado de categoría actualizado');
    loadCatalogos();
    loadCategoriesDropdown();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

async function deleteCategory(id) {
  if (!confirm(`¿Eliminar categoría #${id}?`)) return;
  try {
    await api.delete(`/categorias/${id}`);
    showToast('Categoría eliminada');
    loadCatalogos();
    loadCategoriesDropdown();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

function openModalEmployee() {
  document.getElementById('emp-form').reset();
  document.getElementById('modal-empleado').classList.add('active');
}

async function saveEmployee(e) {
  e.preventDefault();
  const payload = {
    nombre: document.getElementById('emp-nombre').value.trim(),
    fechaNacimiento: document.getElementById('emp-fecha').value || null,
    sexo: document.getElementById('emp-sexo').value
  };

  try {
    await api.post('/empleados', payload);
    showToast('Empleado registrado');
    closeModal('modal-empleado');
    loadCatalogos();
    loadEmployeesDropdowns();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

async function deleteEmployee(id) {
  if (!confirm(`¿Eliminar empleado #${id}?`)) return;
  try {
    await api.delete(`/empleados/${id}`);
    showToast('Empleado eliminado');
    loadCatalogos();
    loadEmployeesDropdowns();
  } catch (error) {
    showToast(error.message, 'error');
  }
}

/* ===================================================================
 * 8. CARGA DE DROPDOWNS PARA FORMULARIOS
 * =================================================================== */
async function loadEmployeesDropdowns() {
  try {
    const emps = await api.get('/empleados');
    const posSelect = document.getElementById('pos-empleado-select');
    const compraSelect = document.getElementById('compra-empleado');

    posSelect.innerHTML = '<option value="">Selecciona cajero/empleado...</option>';
    compraSelect.innerHTML = '<option value="">Selecciona empleado...</option>';

    emps.forEach(e => {
      posSelect.innerHTML += `<option value="${e.idEmpleado}">${e.nombre}</option>`;
      compraSelect.innerHTML += `<option value="${e.idEmpleado}">${e.nombre}</option>`;
    });

    if (emps.length > 0) {
      posSelect.value = emps[0].idEmpleado;
    }
  } catch (error) {
    console.error('Error cargando empleados:', error);
  }
}

async function loadCategoriesDropdown() {
  try {
    const cats = await api.get('/categorias');
    const prodCat = document.getElementById('prod-categoria');
    prodCat.innerHTML = '<option value="">Selecciona categoría...</option>';
    cats.forEach(c => {
      prodCat.innerHTML += `<option value="${c.idCategoria}">${c.descripcion}</option>`;
    });

    // Cargar también productos para modal de compra
    const prods = await api.get('/productos');
    const compraProd = document.getElementById('compra-producto');
    compraProd.innerHTML = '<option value="">Selecciona producto...</option>';
    prods.forEach(p => {
      compraProd.innerHTML += `<option value="${p.idProducto}">${p.nombre} (Stock actual: ${p.stock})</option>`;
    });
  } catch (error) {
    console.error('Error cargando categorías para dropdowns:', error);
  }
}

/* ===================================================================
 * 9. MODALES UTILITARIOS
 * =================================================================== */
function closeModal(id) {
  document.getElementById(id).classList.remove('active');
}

window.addEventListener('click', (e) => {
  if (e.target.classList.contains('modal')) {
    e.target.classList.remove('active');
  }
});
