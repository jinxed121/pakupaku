
class Scoreboard {
    public static final int MAX_SCORES = 10;
    private final AVLTree scores = new AVLTree();

    public void add(ScoreEntry entry) {
        if (scores.size() < MAX_SCORES) {
            scores.insert(entry);
            return;
        }
        ScoreEntry worst = scores.lastEntry();
        if (entry.compareTo(worst) < 0) {
            scores.remove(worst);
            scores.insert(entry);
        }
    }

    public ScoreEntry[] getTopScores() {
        ScoreEntry[] top = new ScoreEntry[MAX_SCORES];
        scores.fillInOrder(top);
        return top;
    }

    public void reset() { scores.clear(); }
}