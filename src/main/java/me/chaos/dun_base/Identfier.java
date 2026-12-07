package me.chaos.dun_base;

public class Identfier {
    String ID;
    String Namespace;
    int Hash;

    public Identfier(String namespace,String ID){
        this.ID = ID;
        this.Namespace = namespace;
        Hash = 31 * ID.hashCode() + 1129 * namespace.hashCode();
    }

    public Identfier getID(){
        return this;
    }

    @Override
    public String toString(){
        return Namespace + "_" + ID;
    }

    @Override
    public int hashCode(){
        return Hash;
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (o == null) return false;
        if (this.getClass() != o.getClass()) return false;
        Identfier OID = (Identfier) o;
        return this.Namespace.equals(OID.Namespace) && this.ID.equals(OID.ID);
    }
}
