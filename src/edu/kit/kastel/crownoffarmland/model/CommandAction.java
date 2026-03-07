package edu.kit.kastel.crownoffarmland.model;

@FunctionalInterface
interface CommandAction {
    void execute(String[] args) throws Exception;
}
