package tags.timesplus;

import java.io.IOException;
import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.BodyContent;
import javax.servlet.jsp.tagext.TagSupport;

public class CalendarTag extends TagSupport {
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

    private int month, year;
    private String cssClass = "";
    public void setMonth(int month) { this.month = month; }
    public void setYear(int year) { this.year = year; }
    public void setCssClass(String cssClass) { this.cssClass = cssClass; }
    @Override public int doEndTag() throws JspException {
        try {
            java.time.YearMonth ym = java.time.YearMonth.of(year, month);
            java.time.LocalDate today = java.time.LocalDate.now();
            StringBuilder sb = new StringBuilder("<table class='").append(cssClass)
                    .append("'><tr><th>Lun</th><th>Mar</th><th>Mer</th><th>Jeu</th><th>Ven</th><th>Sam</th><th>Dim</th></tr><tr>");
            int offset = ym.atDay(1).getDayOfWeek().getValue() - 1;
            for (int i = 0; i < offset; i++) sb.append("<td></td>");
            for (int day = 1; day <= ym.lengthOfMonth(); day++) {
                java.time.LocalDate d = ym.atDay(day);
                sb.append(d.equals(today) ? "<td class='today'>" : "<td>").append(day).append("</td>");
                if ((offset + day) % 7 == 0 && day < ym.lengthOfMonth()) sb.append("</tr><tr>");
            }
            sb.append("</tr></table>");
            setEscapeXml(false);
            return emitResult(sb.toString(), "calendar");
        } catch (Exception e) { return emitError("calendar", e); }
    }
}
