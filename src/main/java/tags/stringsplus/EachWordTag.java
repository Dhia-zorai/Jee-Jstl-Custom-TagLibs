package tags.stringsplus;

import java.io.IOException;
import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.BodyContent;
import javax.servlet.jsp.tagext.TagSupport;

public class EachWordTag extends TagSupport {
    private String value;
    private String var;
    private String scope = "page";
    private boolean escapeXml = true;

    public void setValue(String value) {
        this.value = value;
    }

    public void setVar(String var) {
        this.var = var;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public void setEscapeXml(boolean escapeXml) {
        this.escapeXml = escapeXml;
    }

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
        return EVAL_BODY_BUFFERED;
    }

    private String varIndex;
    private boolean unique = false;
    private String sort = "none";
    private java.util.Iterator<String> it;
    private int idx;

    public void setVarIndex(String varIndex) {
        this.varIndex = varIndex;
    }

    public void setUnique(boolean unique) {
        this.unique = unique;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    @Override
    public int doStartTag() throws JspException {
        try {
            String in = getValue() != null ? getValue() : "";
            if (!in.isBlank()) {
                initIter(in);
                return nextStep() ? EVAL_BODY_INCLUDE : SKIP_BODY;
            }
            return EVAL_BODY_BUFFERED;
        } catch (Exception e) {
            return emitError("eachWord", e);
        }
    }

    @Override
    public int doAfterBody() throws JspException {
        try {
            if (it == null) {
                BodyContent bc = ((javax.servlet.jsp.tagext.BodyTag) this).getBodyContent();
                String txt = bc != null ? bc.getString() : "";
                if (bc != null) {
                    pageContext.getOut().print(txt.substring(0, 0));
                }
                initIter(txt);
                return nextStep() ? EVAL_BODY_AGAIN : SKIP_BODY;
            }
            return nextStep() ? EVAL_BODY_AGAIN : SKIP_BODY;
        } catch (Exception e) {
            return emitError("eachWord", e);
        }
    }

    @Override
    public int doEndTag() throws JspException {
        it = null;
        return EVAL_PAGE;
    }

    private void initIter(String in) {
        String[] raw = in.trim().split("\\s+");
        java.util.List<String> list = unique
                ? new java.util.ArrayList<>(new java.util.LinkedHashSet<>(java.util.Arrays.asList(raw)))
                : new java.util.ArrayList<>(java.util.Arrays.asList(raw));
        if ("asc".equalsIgnoreCase(sort)) {
            list.sort(String.CASE_INSENSITIVE_ORDER);
        } else if ("desc".equalsIgnoreCase(sort)) list.sort(String.CASE_INSENSITIVE_ORDER.reversed());
        it = list.iterator();
        idx = 0;
    }

    private boolean nextStep() {
        if (it == null || !it.hasNext()) return false;
        pageContext.setAttribute(var, it.next());
        if (varIndex != null && !varIndex.isEmpty()) pageContext.setAttribute(varIndex, idx);
        idx++;
        return true;
    }

    private String getValue() {
        return super.value;
    }
}
