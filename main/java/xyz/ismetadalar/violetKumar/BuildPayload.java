package xyz.ismetadalar.violetKumar;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

public class BuildPayload {
    public static String buildPayload(String id, String title, String textFieldName, String defaultTextFieldText, String[] buttonIds, String[] buttonTexts, int[] buttonRowsArray, boolean[] disableWhenTextFieldEmpty, String[] descriptionList) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("id", id);
        jsonObject.addProperty("title", title);
        jsonObject.addProperty("textFieldName", textFieldName);
        jsonObject.addProperty("defaultTextFieldText", defaultTextFieldText);
        jsonObject.addProperty("textFieldMaxLength", 16);
        jsonObject.addProperty("buttonRows", 1);
        jsonObject.addProperty("coloredOutputText", false);
        jsonObject.addProperty("regexFilter", "^[a-zA-Z0-9_]*$");

        JsonArray descriptionArray = new JsonArray();
        for (String description : descriptionList) {
            descriptionArray.add(new JsonPrimitive(description));
        }
        jsonObject.add("descriptionList", descriptionArray);

        JsonArray buttonsArray = new JsonArray();
        for (int i = 0; i < buttonIds.length; i++) {
            JsonObject button = new JsonObject();
            button.addProperty("id", buttonIds[i]);
            button.addProperty("text", buttonTexts[i]);
            button.addProperty("row", buttonRowsArray[i]);
            button.addProperty("disableWhenTextFieldEmpty", disableWhenTextFieldEmpty[i]);
            button.addProperty("width", 150);
            buttonsArray.add(button);
        }
        jsonObject.add("buttons", buttonsArray);
        return jsonObject.toString();
    }
}