<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://www.fsb.tn/taglibs/stringsplus" prefix="str" %>
<!DOCTYPE html>
<html>
<head><meta charset="ISO-8859-1"><title>Tests de TagLib StringsPlus</title></head>
<body>
  <h1>Testons les tag de taglib StringsPlus</h1>
  <str:repeat value="Bonjour" separator=" *** " times="3"/><br/>
  <str:longestWord value="le chat noir"/><br/>
  <str:mask value="1234567890123456" visible="4"/><br/>
  <str:isAnagram value="Marie" other="aimer"/><br/>
  <str:charStats value="abc123" var="st"/>Voyelles: ${st.vowels}<br/>
  <str:eachWord value="un deux trois" var="w">${w} </str:eachWord>
</body>
</html>
