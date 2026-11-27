package src;

public class Curso {
    private String codigo;
    private String idioma;
    private String nivel;
    private String turno;
    private int cupo;

    public Curso(String codigo, String idioma, String nivel, String turno, int cupo) {
        this.codigo = codigo;
        this.idioma = idioma;
        this.nivel = nivel;
        this.turno = turno;
        this.cupo = cupo;
    }

    public String getCodigo() {
        return codigo; 
    }
    public String getIdioma() {
        return idioma; 
        }
    public String getNivel() {
        return nivel; 
        }
    public String getTurno() {
        return turno; 
        }
    public int getCupo() {
        return cupo; 
        }

    public void setCodigo(String codigo) {
        this.codigo = codigo; 
        }
    public void setIdioma(String idioma) {
        this.idioma = idioma; 
        }
    public void setNivel(String nivel) {
        this.nivel = nivel; 
        }
    public void setTurno(String turno) {
        this.turno = turno; 
        }
    public void setCupo(int cupo) {
        this.cupo = cupo; 
        }
}