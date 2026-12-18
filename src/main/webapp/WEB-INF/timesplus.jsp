<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://www.fsb.tn/taglibs/timesplus" prefix="tim" %>
<!DOCTYPE html>
<html>
<head><meta charset="ISO-8859-1"><title>Tests de TagLib TimesPlus</title></head>
<body>
  <h1>Testons les tag de taglib TimesPlus</h1>
  <tim:formatDate date="2026-12-17"/><br/>
  <tim:durationBetween from="22:00" to="01:30"/><br/>
  <tim:addTime time="23:30" duration="01:15"/><br/>
  <tim:convertTimeZone time="12:00" fromZone="Africa/Tunis" toZone="Europe/Paris"/><br/>
  <tim:eachDay from="2026-12-18" to="2026-12-22" var="d" skipWeekends="true">${d} </tim:eachDay><br/>
  <tim:calendar month="12" year="2026"/>
</body>
</html>
