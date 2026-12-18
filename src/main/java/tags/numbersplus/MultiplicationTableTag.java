package tags.numbersplus;

import java.io.IOException;
import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.BodyContent;
import javax.servlet.jsp.tagext.TagSupport;

public class MultiplicationTableTag extends TagSupport {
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

    private int from = 1, to = 10, size = 10;
    private String cssClass = "";
    public void setFrom(int from) { this.from = from; }
    public void setTo(int to) { this.to = to; }
    public void setSize(int size) { this.size = size; }
    public void setCssClass(String cssClass) { this.cssClass = cssClass; }
    @Override public int doEndTag() throws JspException {
        try {
            if (from > to || size <= 0) throw new IllegalArgumentException("bornes invalides");
            StringBuilder sb = new StringBuilder("<table class='").append(cssClass).append("'><tr><th>x</th>");
            for (int c = 1; c <= size; c++) sb.append("<th>").append(c).append("</th>");
            sb.append("</tr>");
            for (int r = from; r <= to; r++) {
                sb.append("<tr><th>").append(r).append("</th>");
                for (int c = 1; c <= size; c++) sb.append("<td>").append(r*c).append("</td>");
                sb.append("</tr>");
            }
            sb.append("</table>");
            setEscapeXml(false);
            return emitResult(sb.toString(), "multiplicationTable");
        } catch (Exception e) { return emitError("multiplicationTable", e); }
    }
}
