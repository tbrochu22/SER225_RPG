package Scripts.TestMap;

import Level.Script;
import ScriptActions.ChangeFlagScriptAction;
import ScriptActions.ConditionalScriptAction;
import ScriptActions.ConditionalScriptActionGroup;
import ScriptActions.CustomRequirement;
import ScriptActions.LockPlayerScriptAction;
import ScriptActions.ScriptAction;
import ScriptActions.TextboxScriptAction;
import ScriptActions.UnlockPlayerScriptAction;
import java.util.ArrayList;

import Battle.LockIn;

public class GlassEyeScript extends Script {

    @Override
    public ArrayList<ScriptAction> loadScriptActions() {
        ArrayList<ScriptAction> scriptActions = new ArrayList<>();

        scriptActions.add(new LockPlayerScriptAction());

        scriptActions.add(new TextboxScriptAction() {{
            addText("'We Are Watching You!'");
            addText("'Does that make you feel uncomfortable?'", new String[] { "Yes", "No" });
        }});

        scriptActions.add(new ConditionalScriptAction() {{
            addConditionalScriptActionGroup(new ConditionalScriptActionGroup() {{
                addRequirement(new CustomRequirement() {
                    @Override
                    public boolean isRequirementMet() {
                        int answer = outputManager.getFlagData("TEXTBOX_OPTION_SELECTION");
                        return answer == 1;
                    }
                });
                addScriptAction(new TextboxScriptAction() {{
                    addText("'Really?!'");
                    addText("'That makes us happy.'");
                    addText("'That you enjoy being watched.'");
                    addText("'We can help you watch others too.'");
                    addText("'Very intently so that you never miss a shot.'");
                    addText("'Brace yourself!'");
                    addText("The Eye shines a bright light from its iris...");
                    addText("And you feel a strange power coursing through your body.");
                    addText("You learned "
                            + new LockIn().getName() + "!");
                    addText("Use 'E' to open the menu and equip it!");
                    addText("'The Gods have blessed you well.'");
                    addText("'Now go forth and watch the world.'");
                    addText("'And remember, we are always watching you.'");
                    addText("'Now. Goodbye.'");
                }});
                addScriptAction(new ChangeFlagScriptAction("move8Unlocked", true));
            }});

            addConditionalScriptActionGroup(new ConditionalScriptActionGroup() {{
                addRequirement(new CustomRequirement() {
                    @Override
                    public boolean isRequirementMet() {
                        int answer = outputManager.getFlagData("TEXTBOX_OPTION_SELECTION");
                        return answer == 0;
                    }
                });
                addScriptAction(new TextboxScriptAction("'You make us uncomfortable.'"));
            }});
        }});

        scriptActions.add(new UnlockPlayerScriptAction());

        return scriptActions;
    }
}