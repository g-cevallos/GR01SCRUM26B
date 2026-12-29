<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Registrar animal | Poliperros</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<main>
  <h1>Registrar animal</h1>

  <c:if test="${empty errores and not empty param.id}">
    <p class="aviso exito" role="status">
      Animal registrado con el ID <strong><c:out value="${param.id}"/></strong> en estado Disponible.
    </p>
  </c:if>
  <c:if test="${not empty errores}">
    <p class="aviso fallo" role="alert">No se registró el animal. Revise los campos marcados.</p>
  </c:if>

  <p>Los campos con <span class="obligatorio">*</span> son obligatorios. Los demás pueden quedar pendientes.</p>

  <%-- novalidate: ValidadorAnimal decide qué es válido y sus mensajes se muestran en cada campo. --%>
  <form method="post" action="${pageContext.request.contextPath}/animales/registrar" novalidate>

    <div class="campo">
      <label for="nombre">Nombre <span class="obligatorio">*</span></label>
      <input type="text" id="nombre" name="nombre" maxlength="100" required
             value="<c:out value='${param.nombre}'/>">
      <span class="error"><c:out value="${errores.nombre}"/></span>
    </div>

    <div class="campo">
      <label for="especie">Especie <span class="obligatorio">*</span></label>
      <input type="text" id="especie" name="especie" maxlength="50" required list="especies"
             value="<c:out value='${param.especie}'/>">
      <datalist id="especies">
        <option value="Perro"></option>
        <option value="Gato"></option>
      </datalist>
      <span class="error"><c:out value="${errores.especie}"/></span>
    </div>

    <div class="campo">
      <label for="raza">Raza</label>
      <input type="text" id="raza" name="raza" maxlength="100"
             value="<c:out value='${param.raza}'/>">
    </div>

    <%-- type="text": con type="number" el navegador envía vacío un valor mal escrito y no se avisaría. --%>
    <div class="campo">
      <label for="edad">Edad (años)</label>
      <input type="text" id="edad" name="edad" inputmode="numeric"
             value="<c:out value='${param.edad}'/>">
      <span class="error"><c:out value="${errores.edad}"/></span>
    </div>

    <div class="campo">
      <label for="sexo">Sexo <span class="obligatorio">*</span></label>
      <select id="sexo" name="sexo" required>
        <option value="">Seleccione</option>
        <option value="Macho" ${param.sexo eq 'Macho' ? 'selected' : ''}>Macho</option>
        <option value="Hembra" ${param.sexo eq 'Hembra' ? 'selected' : ''}>Hembra</option>
      </select>
      <span class="error"><c:out value="${errores.sexo}"/></span>
    </div>

    <div class="campo">
      <label for="tamanio">Tamaño <span class="obligatorio">*</span></label>
      <select id="tamanio" name="tamanio" required>
        <option value="">Seleccione</option>
        <option value="Pequeño" ${param.tamanio eq 'Pequeño' ? 'selected' : ''}>Pequeño</option>
        <option value="Mediano" ${param.tamanio eq 'Mediano' ? 'selected' : ''}>Mediano</option>
        <option value="Grande" ${param.tamanio eq 'Grande' ? 'selected' : ''}>Grande</option>
      </select>
      <span class="error"><c:out value="${errores.tamanio}"/></span>
    </div>

    <div class="campo">
      <label for="fechaIngreso">Fecha de ingreso <span class="obligatorio">*</span></label>
      <input type="date" id="fechaIngreso" name="fechaIngreso" required
             value="<c:out value='${param.fechaIngreso}'/>">
      <span class="error"><c:out value="${errores.fechaIngreso}"/></span>
    </div>

    <div class="campo">
      <label for="origenIngreso">Origen de ingreso</label>
      <input type="text" id="origenIngreso" name="origenIngreso" maxlength="150"
             value="<c:out value='${param.origenIngreso}'/>">
    </div>

    <button type="submit">Guardar</button>
    <a href="${pageContext.request.contextPath}/">Volver al inicio</a>
  </form>
</main>
</body>
</html>
