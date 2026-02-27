package edu.kit.kastel.crownoffarmland.io.commands;

import edu.kit.kastel.crownoffarmland.exceptions.InvalidCommandArgumentException;
import edu.kit.kastel.crownoffarmland.game.CrownOfFarm;
import edu.kit.kastel.crownoffarmland.units.UnitInformation;

import java.util.List;

public class HandCommand extends Command{

    private static final String COMMAND_NAME = "hand";
    private static final String COMMAND_REGEX = "hand\\s*";
    private static final String INDEX_WRAPPER_OPEN = "[";
    private static final String INDEX_WRAPPER_CLOSE = "]";
    private static final String ATTACK_WRAPPER_OPEN = "(";
    private static final String DEFENCE_WRAPPER_CLOSE = ")";
    private static final String COMBATS_STATS_DELIMITER = "/";
    private static final String STATS_DELIMITER = " ";
    private static final String NAME_DELIMITER = " ";
    private static final int INDEX_SHIFT = 1;

    public HandCommand(CommandHandler commandHandler, CrownOfFarm crownOfFarm) {
        super(COMMAND_NAME, COMMAND_REGEX, commandHandler, crownOfFarm);
    }

    public void execute(String[] commandArgument) throws InvalidCommandArgumentException {
        List<UnitInformation> handInformation = crownOfFarm.getHand();
        for (int index = 0; index < handInformation.size(); index++) {
            UnitInformation info = handInformation.get(index);
            StringBuilder stringBuilderInformation = new StringBuilder();
            stringBuilderInformation.append(INDEX_WRAPPER_OPEN + (index + INDEX_SHIFT) + INDEX_WRAPPER_CLOSE);
            stringBuilderInformation.append(STATS_DELIMITER);
            stringBuilderInformation.append(info.qualificator() + NAME_DELIMITER + info.role());
            stringBuilderInformation.append(STATS_DELIMITER);
            stringBuilderInformation.append(ATTACK_WRAPPER_OPEN + info.attackValue() + COMBATS_STATS_DELIMITER + info.defenseValue() + DEFENCE_WRAPPER_CLOSE);
            System.out.println(stringBuilderInformation);
        }

    }
}
