<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Animales disponibles | Poliperros</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<main class="ancho publico">
  <h1>Animales disponibles</h1>

  <p><a href="${pageContext.request.contextPath}/">Volver al inicio</a></p>

  <%-- Lo envía el detalle cuando el animal pedido dejó de estar disponible. --%>
  <c:if test="${param.aviso eq 'animal-no-disponible'}">
    <p class="aviso fallo" role="alert">El animal que buscaba ya no está disponible.</p>
  </c:if>

  <c:choose>
    <c:when test="${empty animales}">
      <p class="aviso vacio" role="status">Por ahora no hay animales disponibles.</p>
    </c:when>
    <c:otherwise>
      <ul class="catalogo">
        <c:forEach var="animal" items="${animales}">
          <li class="tarjeta">
            <h2><c:out value="${animal.nombre}"/></h2>
            <dl>
              <dt>Especie</dt>
              <dd><c:out value="${animal.especie}"/></dd>
              <dt>Edad</dt>
              <dd>
                <c:choose>
                  <c:when test="${animal.edad == null}">Pendiente</c:when>
                  <c:when test="${animal.edad == 0}">Menos de 1 año</c:when>
                  <c:when test="${animal.edad == 1}">1 año</c:when>
                  <c:otherwise>${animal.edad} años</c:otherwise>
                </c:choose>
              </dd>
            </dl>
          </li>
        </c:forEach>
      </ul>
    </c:otherwise>
  </c:choose>
</main>
</body>
</html>
