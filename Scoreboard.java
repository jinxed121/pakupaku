import java.util.List;

class Scoreboard {
    private final AVLTree<ScoreEntry> scores = new AVLTree<>();

    public void add(ScoreEntry entry) { scores.insert(entry); }

    public List<ScoreEntry> getRankedScores() { return scores.inOrder(); }
}
