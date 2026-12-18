<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib uri="http://www.fsb.tn/taglibs/numbersplus" prefix="num" %>
<!DOCTYPE html>
<html>
<head><meta charset="ISO-8859-1"><title>Tests de TagLib NumbersPlus</title></head>
<body>
  <h1>Testons les tag de taglib NumbersPlus</h1>
  <num:primeFactors number="360"/><br/>
  <num:quadratic a="1" b="-3" c="2"/><br/>
  <num:stats values="1,2,3,4,5" var="s"/>Moyenne: ${s.moyenne}<br/>
  <num:primes min="2" max="11" var="p">${p} </num:primes><br/>
  <num:eachFibonacci max="13" var="f">${f} </num:eachFibonacci><br/>
  <num:multiplicationTable from="1" to="3" size="3"/>
</body>
</html>
