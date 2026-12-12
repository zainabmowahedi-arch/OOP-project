package quiz.app;

// The look of the whole app: light modern blue, rounded cards, buttons.
// It is kept inside a Java class so it is always found when the program runs.
final class Theme {

    private Theme() { }

    static final String CSS = """
        /* ---------- General ---------- */
        .root {
            -fx-font-family: "Segoe UI", "Segoe UI Emoji", sans-serif;
            -fx-font-size: 14px;
            -fx-accent: #3b82f6;
            -fx-focus-color: #3b82f6;
            -fx-faint-focus-color: #3b82f622;
        }
        .page-scroll {
            -fx-background: #e8f1ff;
            -fx-background-color: #e8f1ff;
            -fx-padding: 0;
        }
        .page-scroll > .viewport {
            -fx-background-color: linear-gradient(to bottom right, #dbeafe, #eff6ff 60%, #e0f2fe);
        }
        .page {
            -fx-padding: 30 20 30 20;
        }
        .card {
            -fx-background-color: white;
            -fx-background-radius: 20;
            -fx-border-color: #bfdbfe;
            -fx-border-radius: 20;
            -fx-border-width: 1;
            -fx-padding: 30;
            -fx-effect: dropshadow(gaussian, rgba(37, 99, 235, 0.18), 28, 0.2, 0, 8);
        }

        /* ---------- Text ---------- */
        .logo { -fx-font-size: 52px; }
        .title { -fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1e40af; }
        .subtitle { -fx-font-size: 13px; -fx-text-fill: #64748b; }
        .section-title { -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2563eb; -fx-padding: 6 0 0 0; }
        .hint { -fx-text-fill: #64748b; }

        /* ---------- Inputs ---------- */
        .text-field {
            -fx-background-color: #f5f9ff;
            -fx-background-radius: 10;
            -fx-border-color: #bfdbfe;
            -fx-border-radius: 10;
            -fx-padding: 9 12 9 12;
        }
        .text-field:focused {
            -fx-background-color: white;
            -fx-border-color: #3b82f6;
        }
        .combo-box {
            -fx-background-color: #f5f9ff;
            -fx-background-radius: 10;
            -fx-border-color: #bfdbfe;
            -fx-border-radius: 10;
        }

        /* ---------- Buttons ---------- */
        .button {
            -fx-background-radius: 10;
            -fx-font-weight: bold;
            -fx-padding: 9 18 9 18;
            -fx-cursor: hand;
        }
        .primary {
            -fx-background-color: linear-gradient(to bottom, #60a5fa, #2563eb);
            -fx-text-fill: white;
        }
        .primary:hover { -fx-background-color: linear-gradient(to bottom, #3b82f6, #1d4ed8); }
        .secondary { -fx-background-color: #dbeafe; -fx-text-fill: #1e40af; }
        .secondary:hover { -fx-background-color: #bfdbfe; }
        .danger { -fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; }
        .danger:hover { -fx-background-color: #fecaca; }

        /* ---------- Lists ---------- */
        .list-view {
            -fx-background-color: #f5f9ff;
            -fx-background-radius: 12;
            -fx-border-color: #bfdbfe;
            -fx-border-radius: 12;
            -fx-padding: 4;
        }
        .list-cell {
            -fx-background-color: transparent;
            -fx-text-fill: #1e293b;
            -fx-padding: 10;
        }
        .list-cell:filled:hover { -fx-background-color: #e0edff; -fx-background-radius: 8; }
        .list-cell:filled:selected {
            -fx-background-color: linear-gradient(to right, #3b82f6, #60a5fa);
            -fx-background-radius: 8;
            -fx-text-fill: white;
        }

        /* ---------- Messages ---------- */
        .status {
            -fx-background-radius: 10;
            -fx-padding: 10 14 10 14;
            -fx-font-weight: bold;
        }
        .status-ok { -fx-background-color: #dcfce7; -fx-text-fill: #166534; }
        .status-error { -fx-background-color: #fee2e2; -fx-text-fill: #991b1b; }
        .info-box {
            -fx-background-color: #eff6ff;
            -fx-background-radius: 12;
            -fx-border-color: #bfdbfe;
            -fx-border-radius: 12;
            -fx-padding: 14;
        }

        /* ---------- Taking a quiz ---------- */
        .question-card {
            -fx-background-color: #f5f9ff;
            -fx-background-radius: 14;
            -fx-border-color: #bfdbfe;
            -fx-border-radius: 14;
            -fx-padding: 16;
        }
        .question-text { -fx-font-weight: bold; -fx-text-fill: #1e293b; -fx-font-size: 15px; }
        .radio-button {
            -fx-padding: 6 0 6 4;
            -fx-font-size: 14px;
            -fx-text-fill: #1e293b;
        }
        .radio-button .radio {
            -fx-background-color: white;
            -fx-border-color: #93c5fd;
            -fx-border-radius: 50;
            -fx-background-radius: 50;
        }
        .radio-button:selected .radio { -fx-border-color: #2563eb; }
        .radio-button:selected .radio .dot { -fx-background-color: #2563eb; }

        /* ---------- Result ---------- */
        .score-banner {
            -fx-background-color: linear-gradient(to right, #2563eb, #60a5fa);
            -fx-background-radius: 16;
            -fx-padding: 22;
        }
        .score-big { -fx-font-size: 42px; -fx-font-weight: bold; -fx-text-fill: white; }
        .score-text { -fx-font-size: 16px; -fx-text-fill: white; }
        .answer-correct {
            -fx-background-color: #f0fdf4;
            -fx-background-radius: 14;
            -fx-border-color: #86efac;
            -fx-border-radius: 14;
            -fx-padding: 16;
        }
        .answer-wrong {
            -fx-background-color: #fef2f2;
            -fx-background-radius: 14;
            -fx-border-color: #fca5a5;
            -fx-border-radius: 14;
            -fx-padding: 16;
        }
        .correct-text { -fx-text-fill: #15803d; -fx-font-weight: bold; }
        .wrong-text { -fx-text-fill: #b91c1c; -fx-font-weight: bold; }
        .opt-correct {
            -fx-background-color: #dcfce7;
            -fx-text-fill: #166534;
            -fx-font-weight: bold;
            -fx-background-radius: 8;
            -fx-padding: 8 12 8 12;
        }
        .opt-wrong {
            -fx-background-color: #fee2e2;
            -fx-text-fill: #991b1b;
            -fx-font-weight: bold;
            -fx-background-radius: 8;
            -fx-padding: 8 12 8 12;
        }
        .opt-neutral {
            -fx-background-color: white;
            -fx-text-fill: #334155;
            -fx-background-radius: 8;
            -fx-border-color: #e2e8f0;
            -fx-border-radius: 8;
            -fx-padding: 8 12 8 12;
        }

        /* ---------- Leaderboard and results ---------- */
        .leader-row {
            -fx-background-color: #f5f9ff;
            -fx-background-radius: 12;
            -fx-border-color: #dbeafe;
            -fx-border-radius: 12;
            -fx-padding: 12 16 12 16;
        }
        .leader-top { -fx-background-color: #fff7e0; -fx-border-color: #fde68a; }
        .medal { -fx-font-size: 20px; -fx-min-width: 40; }
        .leader-name { -fx-font-weight: bold; -fx-text-fill: #1e293b; }
        .leader-score { -fx-font-weight: bold; -fx-text-fill: #1d4ed8; }
        """;
}