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

    <c:set var="datos" value="${param}"/>
    <%@ include file="camposAnimal.jspf" %>

    <button type="submit">Guardar</button>
    <a href="${pageContext.request.contextPath}/">Volver al inicio</a>
  </form>
</main>
</body>
</html>
