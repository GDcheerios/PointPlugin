package org.pointsPlugin;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.HashMap;
import java.util.Map;

public class PointScoreboard {

    private final org.bukkit.scoreboard.ScoreboardManager manager;
    private final Scoreboard board;
    private final Objective objective;
    private final Map<String, String> mirroredTeams = new HashMap<>();

    public PointScoreboard() {
        // Initialize the server's scoreboard manager
        this.manager = Bukkit.getScoreboardManager();

        // Create a new scoreboard
        assert manager != null;
        this.board = manager.getNewScoreboard();

        // Register an Objective if it doesn't exist
        this.objective = board.registerNewObjective("points", "dummy", "Player Points");
        this.objective.setDisplaySlot(org.bukkit.scoreboard.DisplaySlot.SIDEBAR); // Display on the sidebar
    }

    // Method to set points for a specific player
    public void setPoint(Player player, int points) {
        mirrorTeam(player);

        // Retrieve the player's score on the scoreboard
        Score score = objective.getScore(player.getName());

        // Update the score with the new points value
        score.setScore(points);

        // Assign the updated scoreboard to the player
        player.setScoreboard(board);
    }

    public void removePlayer(Player player) {
        board.resetScores(player.getName());
        Team team = board.getEntryTeam(player.getName());
        if (team != null) {
            team.removeEntry(player.getName());
        }
    }

    private void mirrorTeam(Player player) {
        Team source = null;
        if (manager.getMainScoreboard() != null) {
            source = manager.getMainScoreboard().getEntryTeam(player.getName());
        }
        if (source == null && player.getScoreboard() != board) {
            source = player.getScoreboard().getEntryTeam(player.getName());
        }

        Team oldTeam = board.getEntryTeam(player.getName());
        if (oldTeam != null && (source == null || !oldTeam.getName().equals(mirroredTeamName(source)))) {
            oldTeam.removeEntry(player.getName());
        }
        if (source == null) {
            return;
        }

        String teamName = mirroredTeamName(source);
        Team target = board.getTeam(teamName);
        if (target == null) {
            target = board.registerNewTeam(teamName);
        }
        target.setPrefix(source.getPrefix());
        target.setSuffix(source.getSuffix());
        target.setColor(source.getColor() == null ? ChatColor.RESET : source.getColor());
        target.addEntry(player.getName());
    }

    private String mirroredTeamName(Team source) {
        return mirroredTeams.computeIfAbsent(source.getName(), ignored -> {
            String candidate = "pt" + Integer.toHexString(source.getName().hashCode());
            return candidate.length() > 16 ? candidate.substring(0, 16) : candidate;
        });
    }
}
