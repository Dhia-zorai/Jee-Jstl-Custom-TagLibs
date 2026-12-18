package tags.numbersplus;

import java.io.IOException;
import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.BodyContent;
import javax.servlet.jsp.tagext.TagSupport;

public class QuadraticTag extends TagSupport {
    private String value;
    private String var;
    private String scope = "page";
    private boolean escapeXml = true;

    public void setValue(String value) { this.value = value; }
    public void setVar(String var) { this.var = var; }
    public void setScope(String scope) { this.scope = scope; }
    public void setEscapeXml(boolean escapeXml) { this.escapeXml = escapeXml; }

    protected String resolveText() {
        if (value != null) return value;
        if (this instanceof javax.servlet.jsp.tagext.BodyTag) {
            BodyContent bc = ((javax.servlet.jsp.tagext.BodyTag) this).getBodyContent();
            if (bc != null) return bc.getString();
        }
        return "";
    }

    protected int emitResult(Object result, String tagName) throws JspException {
        if (result instanceof String && ((String) result).startsWith("[Erreur ")) {
            if (var != null && !var.isEmpty()) {
                pageContext.setAttribute(var, result, resolveScope());
                return EVAL_PAGE;
            }
        }
        try {
            if (var != null && !var.isEmpty()) {
                pageContext.setAttribute(var, result, resolveScope());
            } else {
                String out = String.valueOf(result == null ? "" : result);
                if (escapeXml && result instanceof String) {
                    out = out.replace("&", "&amp;")
                             .replace("<", "&lt;")
                             .replace(">", "&gt;")
                             .replace("\"", "&quot;")
                             .replace("'", "&#39;");
                }
                pageContext.getOut().print(out);
            }
        } catch (IOException e) {
            throw new JspException(e);
        }
        return EVAL_PAGE;
    }

    protected int emitError(String tagName, Exception e) throws JspException {
        return emitResult("[Erreur " + tagName + " : " + e.getMessage() + "]", tagName);
    }

    private int resolveScope() {
        if ("request".equals(scope)) return PageContext.REQUEST_SCOPE;
        if ("session".equals(scope)) return PageContext.SESSION_SCOPE;
        if ("application".equals(scope)) return PageContext.APPLICATION_SCOPE;
        return PageContext.PAGE_SCOPE;
    }

    @Override
    public int doStartTag() throws JspException {
        return SKIP_BODY;
    }

    private double a, b, c;
    public void setA(double a) { this.a = a; }
    public void setB(double b) { this.b = b; }
    public void setC(double c) { this.c = c; }
    public static class Solution implements java.io.Serializable {
        private double delta; private int nombreSolutions; private String x1, x2, message; private boolean complexe;
        public double getDelta() { return delta; }
        public int getNombreSolutions() { return nombreSolutions; }
        public String getX1() { return x1; }
        public String getX2() { return x2; }
        public String getMessage() { return message; }
        public boolean isComplexe() { return complexe; }
    }
    @Override public int doEndTag() throws JspException {
        try {
            Solution s = new Solution();
            if (a == 0) {
                if (b == 0) { s.nombreSolutions = c == 0 ? -1 : 0; s.message = c == 0 ? "Infini" : "Aucune solution"; }
                else { s.nombreSolutions = 1; s.x1 = String.valueOf(-c / b); s.message = "x = " + s.x1; }
            } else {
                double d = b*b - 4*a*c; s.delta = d;
                if (d > 0) { s.nombreSolutions = 2; s.x1 = String.valueOf((-b-Math.sqrt(d))/(2*a)); s.x2 = String.valueOf((-b+Math.sqrt(d))/(2*a)); s.message = "x1=" + s.x1 + ", x2=" + s.x2; }
                else if (d == 0) { s.nombreSolutions = 1; s.x1 = String.valueOf(-b/(2*a)); s.message = "x = " + s.x1; }
                else { s.complexe = true; s.nombreSolutions = 2; double p = -b/(2*a), q = Math.sqrt(-d)/(2*a); s.x1 = p+"-"+q+"i"; s.x2 = p+"+"+q+"i"; s.message = s.x1 + " ; " + s.x2; }
            }
            return emitResult((var != null && !var.isEmpty()) ? s : s.message, "quadratic");
        } catch (Exception e) { return emitError("quadratic", e); }
    }
}
