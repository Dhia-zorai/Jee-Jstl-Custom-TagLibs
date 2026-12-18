package tags.timesplus;

import java.io.IOException;
import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.BodyContent;
import javax.servlet.jsp.tagext.TagSupport;

public class EachDayTag extends TagSupport {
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

    private String from, to, varIndex;
    private boolean skipWeekends = false;
    private java.util.Iterator<String> it;
    private int idx;
    public void setFrom(String from) { this.from = from; }
    public void setTo(String to) { this.to = to; }
    public void setVarIndex(String varIndex) { this.varIndex = varIndex; }
    public void setSkipWeekends(boolean skipWeekends) { this.skipWeekends = skipWeekends; }

    @Override public int doStartTag() throws JspException {
        try {
            java.time.LocalDate s = java.time.LocalDate.parse(from), e = java.time.LocalDate.parse(to);
            if (s.isAfter(e)) throw new IllegalArgumentException("from > to");
            java.util.List<String> list = new java.util.ArrayList<>();
            for (java.time.LocalDate d = s; !d.isAfter(e); d = d.plusDays(1)) {
                int dow = d.getDayOfWeek().getValue();
                if (skipWeekends && (dow == 6 || dow == 7)) continue;
                list.add(d.toString());
            }
            it = list.iterator(); idx = 0;
            return nextStep() ? EVAL_BODY_INCLUDE : SKIP_BODY;
        } catch (Exception ex) { return emitError("eachDay", ex); }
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
