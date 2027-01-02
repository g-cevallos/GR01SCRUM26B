<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Animales registrados | Poliperros</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<main class="ancho">
  <h1>Animales registrados</h1>

  <p>
    <a href="${pageContext.request.contextPath}/animales/registrar">Registrar animal</a> |
    <a href="${pageContext.request.contextPath}/">Volver al inicio</a>
  </p>

  <c:choose>
    <c:when test="${empty animales}">
      <p class="aviso vacio" role="status">Todavía no hay animales registrados.</p>
    </c:when>
    <c:otherwise>
      <div class="tabla">
        <table>
          <thead>
            <tr>
              <th scope="col">ID</th>
              <th scope="col">Nombre</th>
              <th scope="col">Especie</th>
              <th scope="col">Raza</th>
              <th scope="col">Edad (años)</th>
              <th scope="col">Sexo</th>
              <th scope="col">Tamaño</th>
              <th scope="col">Fecha de ingreso</th>
              <th scope="col">Origen de ingreso</th>
              <th scope="col">Estado</th>
              <th scope="col">Acciones</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="animal" items="${animales}">
              <tr>
                <td>${animal.id}</td>
                <td><c:out value="${animal.nombre}"/></td>
                <td><c:out value="${animal.especie}"/></td>
                <td><c:out value="${empty animal.raza ? 'Pendiente' : animal.raza}"/></td>
                <%-- "== null" y no "empty": una edad de 0 años es un dato válido. --%>
                <td>${animal.edad == null ? 'Pendiente' : animal.edad}</td>
                <td><c:out value="${animal.sexo}"/></td>
                <td><c:out value="${animal.tamanio}"/></td>
                <td>${animal.fechaIngreso}</td>
                <td><c:out value="${empty animal.origenIngreso ? 'Pendiente' : animal.origenIngreso}"/></td>
                <td>
                  <c:choose>
                    <c:when test="${animal.estado eq 'Disponible'}"><c:set var="claseEstado" value="disponible"/></c:when>
                    <c:when test="${animal.estado eq 'En proceso de adopción'}"><c:set var="claseEstado" value="en-proceso"/></c:when>
                    <c:when test="${animal.estado eq 'Adoptado'}"><c:set var="claseEstado" value="adoptado"/></c:when>
                    <c:otherwise><c:set var="claseEstado" value=""/></c:otherwise>
                  </c:choose>
                  <span class="estado ${claseEstado}"><c:out value="${animal.estado}"/></span>
                </td>
                <td>
                  <a href="${pageContext.request.contextPath}/animales/editar?id=${animal.id}"
                     aria-label="Editar a <c:out value='${animal.nombre}'/>">Editar</a>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </c:otherwise>
  </c:choose>
</main>
</body>
</html>
