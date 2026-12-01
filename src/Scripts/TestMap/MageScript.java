package Scripts.TestMap;

import java.util.ArrayList;

import Level.Script;
import Battle.HighJumpKick;
import ScriptActions.*;

// script for talking to the mage npc at the start of the rocky path
// gives the player a short introduction
public class MageScript extends Script {

    @Override
    public ArrayList<ScriptAction> loadScriptActions() {
        ArrayList<ScriptAction> scriptActions = new ArrayList<>();

        scriptActions.add(new LockPlayerScriptAction());
        scriptActions.add(new NPCFacePlayerScriptAction());

        scriptActions.add(new ConditionalScriptAction() {{
            //Stage 7 - the Mage has been beaten
            addConditionalScriptActionGroup(new ConditionalScriptActionGroup() {{
            addRequirement(new FlagRequirement("hasBeatenMage", true));
            addScriptAction(new TextboxScriptAction() {{
            addText("You have mastered every technique I know.");
            addText("The path is yours, traveler.");
            }});
            }});
            //Stage 6 - every move is unlocked, so the Mage challenges the player
            // PlayLevelScreen watches for "mageFightRequested" and starts the fight once this textbox closes
            // (losing just sends the player back to the start, and talking to the Mage again re-offers the fight)
            addConditionalScriptActionGroup(new ConditionalScriptActionGroup() {{
            addRequirement(new FlagRequirement("MageBossUnlocked", true));
            addRequirement(new FlagRequirement("hasBeatenMage", false));
            addScriptAction(new TextboxScriptAction() {{
            addText("You have collected every technique on this journey.");
            addText("Impressive... but a true master must be tested.");
            addText("Show me everything you have learned!");
            }});
            addScriptAction(new ChangeFlagScriptAction("mageFightRequested", true));
            }});
            //Stage 5 - Boss 3 defeated, but all moves are not unlocked
            addConditionalScriptActionGroup(new ConditionalScriptActionGroup() {{
            addRequirement(new FlagRequirement("hasBeatenBoss3", true));
            addRequirement(new FlagRequirement("MageBossUnlocked", false));
            addScriptAction(new TextboxScriptAction() {{
            addText("I see you have beated the king of slimes.");
            addText("Impressive work hero.");
            addText("I have something to tell you.");
            addText("But only if you return having learned every technique.");
            addText("I will be waiting for you here when you are ready.");
            addText("Go forth and learn all there is to know!");
            }});
            }});
            //Stage 4
            addConditionalScriptActionGroup(new ConditionalScriptActionGroup() {{
            addRequirement(new FlagRequirement("killQuestComplete", true));
            addRequirement(new FlagRequirement("hasBeatenBoss3", false));
            addScriptAction(new TextboxScriptAction("The path is much safer thanks to you."));
            }});
            //Stage 3
            addConditionalScriptActionGroup(new ConditionalScriptActionGroup() {{
            addRequirement(new FlagRequirement("killQuestReady", true));
            addRequirement(new FlagRequirement("killQuestComplete", false));
            addScriptAction(new TextboxScriptAction() {{
            addText("You defeated the beasts roaming this path!");
            addText("As thanks, let me teach you a technique.");
            addText("You learned " + new HighJumpKick().getName() + "!");
            addText("Use 'E' to open the menu and equip it!");
            }});
            addScriptAction(new ChangeFlagScriptAction("killQuestStarted", true));
            addScriptAction(new ChangeFlagScriptAction("killQuestComplete", true));
            addScriptAction(new ChangeFlagScriptAction("move7Unlocked", true));
            }});
            //Stage 2
            addConditionalScriptActionGroup(new ConditionalScriptActionGroup() {{
            addRequirement(new FlagRequirement("killQuestStarted", true));
            addScriptAction(new TextboxScriptAction() {{
            addText("Some of those beasts are still roaming around.");
            addText("Defeat all three and come back to me!");
            }});
            }});
            //Stage 1
            addConditionalScriptActionGroup(new ConditionalScriptActionGroup() {{
            addRequirement(new FlagRequirement("killQuestStarted", false));
            addScriptAction(new TextboxScriptAction() {{
            addText("Ah, a traveler! Welcome.");
            addText("There are dangerous creatures here.");
            addText("Worse, three beasts roam freely along this path.");
            addText("Defeat all three and I will teach you a secret move.");
        }});
    addScriptAction(new ChangeFlagScriptAction("killQuestStarted", true));
}});
        }});
        

        scriptActions.add(new UnlockPlayerScriptAction());

        return scriptActions;
    }
}