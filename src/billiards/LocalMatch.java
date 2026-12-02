package billiards;

final class LocalMatch {
    enum Player {
        FIRST(1, "Игрок 1", "Сплошные"),
        SECOND(9, "Игрок 2", "Полосатые");

        final int firstBall;
        final String label;
        final String group;

        Player(int firstBall, String label, String group) {
            this.firstBall = firstBall;
            this.label = label;
            this.group = group;
        }

        int score(int sunk) { return Integer.bitCount((sunk >>> (firstBall - 1)) & 0x7f); }

        Player opponent() { return this == FIRST ? SECOND : FIRST; }
    }

    record Setup(CueSkin firstCue, CueSkin secondCue, TableSkin table) {
        CueSkin cue(Player player) { return player == Player.FIRST ? firstCue : secondCue; }
    }

    private Player turn = Player.FIRST;
    private Player winner;
    private int sunk;
    private int beforeShot;
    private boolean scratched;

    Player turn() { return turn; }
    Player winner() { return winner; }

    void accept(BilliardsModel.Event event) {
        switch (event.kind()) {
            case SHOT -> {
                beforeShot = sunk;
                scratched = false;
            }
            case POCKET -> {
                if (event.ball() == 0) scratched = true;
                else sunk |= 1 << (event.ball() - 1);
            }
            case STOPPED -> {
                if (((sunk ^ beforeShot) & (1 << 7)) != 0) {
                    winner = turn.score(beforeShot) == 7 && !scratched ? turn : turn.opponent();
                } else if (scratched || turn.score(sunk) == turn.score(beforeShot)) {
                    turn = turn.opponent();
                }
            }
            default -> { }
        }
    }
}
