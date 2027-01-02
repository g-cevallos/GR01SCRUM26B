<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Editar animal | Poliperros</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<main>
  <h1>Editar animal</h1>

  <c:if test="${not empty errores}">
    <p class="aviso fallo" role="alert">No se guardaron los cambios. Revise los campos marcados.</p>
  </c:if>

  <p>Los campos con <span class="obligatorio">*</span> son obligatorios. Los demás pueden quedar pendientes.</p>

  <%-- novalidate: ValidadorAnimal decide qué es válido y sus mensajes se muestran en cada campo. --%>
  <form method="post" action="${pageContext.request.contextPath}/animales/editar" novalidate>
    <input type="hidden" name="id" value="<c:out value='${param.id}'/>">

    <%-- Si hubo errores se conserva lo que escribió el encargado; si no, se muestran los datos guardados. --%>
    <c:set var="datos" value="${empty errores ? animal : param}"/>
    <%@ include file="camposAnimal.jspf" %>

    <button type="submit">Guardar cambios</button>
  </form>
</main>
</body>
</html>
