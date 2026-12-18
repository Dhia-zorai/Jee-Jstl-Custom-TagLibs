package tags.stringsplus;

import java.io.IOException;
import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.BodyContent;
import javax.servlet.jsp.tagext.TagSupport;

public class CharStatsTag extends TagSupport {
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
        return EVAL_BODY_INCLUDE;
    }

    public static class CharStats implements java.io.Serializable {
        private int letters, digits, vowels, consonants, spaces, others;

        public int getLetters() {
            return letters;
        }

        public int getDigits() {
            return digits;
        }

        public int getVowels() {
            return vowels;
        }

        public int getConsonants() {
            return consonants;
        }

        public int getSpaces() {
            return spaces;
        }

        public int getOthers() {
            return others;
        }
    }

    @Override
    public int doEndTag() throws JspException {
        try {
            if (getVar() == null || getVar().isEmpty()) throw new IllegalArgumentException("var requis");
            String in = resolveText();
            CharStats st = new CharStats();
            for (char c : in.toCharArray()) {
                if (Character.isWhitespace(c)) {
                    st.spaces++;
                } else if (Character.isDigit(c)) {
                    st.digits++;
                } else if (Character.isLetter(c)) {
                    st.letters++;
                    char l = Character.toLowerCase(c);
                    if ("aeiouyéèêëàâäîïôöùûü".indexOf(l) >= 0) {
                        st.vowels++;
                    } else {
                        st.consonants++;
                    }
                } else {
                    st.others++;
                }
            }
            return emitResult(st, "charStats");
        } catch (Exception e) {
            return emitError("charStats", e);
        }
    }

    private String getVar() {
        return super.var;
    }
}
