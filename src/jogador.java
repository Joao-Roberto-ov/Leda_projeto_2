public class jogador {
private String id;
private String nick;
private int level;
private boolean isVip;


    public Jogador(String id, String nick, int level, boolean isVip){
        this.id = id;
        this.nick = nick;
        this.level = level;
        this.isVip = isVip;
    }

    public String getId() {
        return id;
    }

    public String getNick() {
        return nick;
    }

    public int getLevel(){
        return level;
    }

    public boolean isVip(){
        return isVip;
    }

    @Override
    public String toString(){
        return "["+ id +"] " + nick + " Lvl: " + level + ")";
    }
}