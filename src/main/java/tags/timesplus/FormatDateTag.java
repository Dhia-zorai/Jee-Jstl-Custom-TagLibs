package tags.timesplus;

import java.io.IOException;
import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.BodyContent;
import javax.servlet.jsp.tagext.TagSupport;

public class FormatDateTag extends TagSupport {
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

    private String date, pattern, style = "long";
    public void setDate(String date) { this.date = date; }
    public void setPattern(String pattern) { this.pattern = pattern; }
    public void setStyle(String style) { this.style = style; }
    @Override public int doEndTag() throws JspException {
        try {
            java.time.LocalDate d = java.time.LocalDate.parse(date);
            String out = (pattern != null && !pattern.isBlank())
                ? d.format(java.time.format.DateTimeFormatter.ofPattern(pattern, java.util.Locale.FRENCH))
                : d.format(java.time.format.DateTimeFormatter.ofLocalizedDate(java.time.format.FormatStyle.LONG).withLocale(java.util.Locale.FRENCH));
            return emitResult(out, "formatDate");
        } catch (Exception e) { return emitError("formatDate", e); }
    }
}
