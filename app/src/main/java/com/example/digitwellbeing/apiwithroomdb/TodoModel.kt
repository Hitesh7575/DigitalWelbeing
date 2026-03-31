package com.example.digitwellbeing.apiwithroomdb


import com.google.gson.annotations.SerializedName
import com.google.gson.annotations.Expose

data class TodoModel(
    @SerializedName("limit")
    @Expose
    var limit: Int,
    @SerializedName("skip")
    @Expose
    var skip: Int,
    @SerializedName("todos")
    @Expose
    var todos: List<Todo>,
    @SerializedName("total")
    @Expose
    var total: Int
) {
    data class Todo(
        @SerializedName("completed")
        @Expose
        var completed: Boolean,
        @SerializedName("id")
        @Expose
        var id: Int,
        @SerializedName("todo")
        @Expose
        var todo: String,
        @SerializedName("userId")
        @Expose
        var userId: Int
    )
}