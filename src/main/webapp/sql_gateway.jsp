<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
	<title>Gateway</title>
 	<link rel="stylesheet" href="styles/main.css" type="text/css"/>
</head>
<body>

<c:if test="${sqlStatement == null}">
    <c:set var="sqlStatement" value="select * from users"/>
</c:if>

<h1>The SQL Gateway</h1>
<p>Enter an SQL statement and click the Execute button</p>
<p><b>SQL statement:</b></p>
<form action="sqlGateway" method="post">
    <textarea name="sqlStatement" cols="60" rows="8">${sqlStatement}</textarea>
    <br>
    <input type="submit" value="Execute">
</form>

<p><b>SQL result:</b></p>
${sqlResult}

<p><a href="index.jsp">Back to Join our email list</a></p>

</body>
</html>
