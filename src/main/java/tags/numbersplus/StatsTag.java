package tags.numbersplus;

import java.io.IOException;
import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.BodyContent;
import javax.servlet.jsp.tagext.TagSupport;

public class StatsTag extends TagSupport {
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

    private String values;
    public void setValues(String values) { this.values = values; }
    public static class Stats implements java.io.Serializable {
        private double min, max, somme, moyenne, mediane, ecartType;
        public double getMin() { return min; } public double getMax() { return max; }
        public double getSomme() { return somme; } public double getMoyenne() { return moyenne; }
        public double getMediane() { return mediane; } public double getEcartType() { return ecartType; }
    }
    @Override public int doEndTag() throws JspException {
        try {
            if (var == null || var.isEmpty()) throw new IllegalArgumentException("var requis");
            if (values == null || values.isBlank()) throw new IllegalArgumentException("liste vide");
            String[] p = values.split(",");
            double[] arr = new double[p.length];
            double sum = 0;
            for (int i = 0; i < p.length; i++) { arr[i] = Double.parseDouble(p[i].trim()); sum += arr[i]; }
            java.util.Arrays.sort(arr);
            Stats st = new Stats();
            st.min = arr[0]; st.max = arr[arr.length-1]; st.somme = sum; st.moyenne = sum / arr.length;
            st.mediane = arr.length % 2 == 1 ? arr[arr.length/2] : (arr[arr.length/2-1]+arr[arr.length/2])/2.0;
            double sq = 0; for (double v : arr) sq += (v - st.moyenne)*(v - st.moyenne);
            st.ecartType = Math.sqrt(sq / arr.length);
            return emitResult(st, "stats");
        } catch (Exception e) { return emitError("stats", e); }
    }
}
