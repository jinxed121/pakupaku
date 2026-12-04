
class ScoreEntry implements Comparable<ScoreEntry> {
    private static int nextId = 0;
    private final int id = nextId++;

    protected final String playerName;
    protected final int totalScore;

    public ScoreEntry(String playerName, int totalScore) {
        this.playerName = (playerName == null || playerName.isBlank()) ? "Player" : playerName;
        this.totalScore = totalScore;
    }

    @Override
    public int compareTo(ScoreEntry other) {
        if (other.totalScore != this.totalScore) return Integer.compare(other.totalScore, this.totalScore);
        else return Integer.compare(this.id, other.id);
    }

    @Override
    public String toString() {
        return playerName + " - " + totalScore + " pts";
    }
}


