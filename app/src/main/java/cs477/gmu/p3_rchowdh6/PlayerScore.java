package cs477.gmu.p3_rchowdh6;

import java.util.Map;

public class PlayerScore implements Comparable<PlayerScore>{

    String user_id;

    double score;


    public PlayerScore(String user_id, double score) {
        this.user_id = user_id;
        this.score = score;

    }

    @Override
    public int compareTo(PlayerScore o) {


        return Double.compare(o.score, this.score);
    }
}
