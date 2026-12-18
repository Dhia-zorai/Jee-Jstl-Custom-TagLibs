package tags.numbersplus;

import java.io.IOException;
import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.BodyContent;
import javax.servlet.jsp.tagext.TagSupport;

public class PrimesTag extends TagSupport {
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

    private long min, max;
    private String varIndex;
    private java.util.Iterator<Long> it;
    private int idx;
    public void setMin(long min) { this.min = min; }
    public void setMax(long max) { this.max = max; }
    public void setVarIndex(String varIndex) { this.varIndex = varIndex; }

    @Override public int doStartTag() throws JspException {
        try {
            if (min > max) throw new IllegalArgumentException("min > max");
            java.util.List<Long> list = new java.util.ArrayList<>();
            for (long n = Math.max(2, min); n <= max; n++) {
                boolean p = true;
                for (long d = 2; d*d <= n; d++) if (n % d == 0) { p = false; break; }
                if (p) list.add(n);
            }
            it = list.iterator(); idx = 0;
            return nextStep() ? EVAL_BODY_INCLUDE : SKIP_BODY;
        } catch (Exception e) { return emitError("primes", e); }
    }
    @Override public int doAfterBody() throws JspException {
        return nextStep() ? EVAL_BODY_AGAIN : SKIP_BODY;
    }
    @Override public int doEndTag() throws JspException { it = null; return EVAL_PAGE; }
    private boolean nextStep() {
        if (it == null || !it.hasNext()) return false;
        pageContext.setAttribute(var, it.next());
        if (varIndex != null && !varIndex.isEmpty()) pageContext.setAttribute(varIndex, idx);
        idx++; return true;
    }
}
