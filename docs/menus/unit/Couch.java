package dev.couchcraft.context;
import java.util.*;
class PlayerContext { int hurtTime; boolean open,modal; PlayerContext gui=this; PlayerContext player(){return this;} boolean isAlive(){return true;} Object screen(){return open?this:null;} Object overlay(){return modal?this:null;} int slot; PlayerContext(int slot){this.slot=slot;} }
class Couch {
 static List<PlayerContext> all=new ArrayList<>();
 static PlayerContext current;
 static List<PlayerContext> contexts(){return all;}
 static PlayerContext current(){return current;}
}
