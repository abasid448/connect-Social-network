package com.abcoding.connect.presentation.person_list

/** Which people a person list shows. Its subject is a user, or a post for [Likes]. */
enum class PersonListKind {
    Followers,
    Following,
    Likes,
}
