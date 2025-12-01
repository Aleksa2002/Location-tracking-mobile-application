package com.example.findteacher.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.example.findteacher.R
import com.example.findteacher.models.Teacher
import com.example.findteacher.models.User

@Composable
fun SearchBar(
    modifier: Modifier = Modifier,
    searchText: String,
    onSearchChange: (String) -> Unit,
    onSearchClear: () -> Unit,
    onResultClick: (String) -> Unit,
    teachers: List<Teacher>
) {
    var active by remember {
        mutableStateOf(false)
    }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .wrapContentSize()
            .padding(dimensionResource(id = R.dimen.padding_small))
            .background(color = MaterialTheme.colorScheme.surface)
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = {
                onSearchChange(it)
                active = true },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = stringResource(id = R.string.search)) },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = "")
            },
            trailingIcon = {
                Icon(
                    modifier = Modifier.clickable {
                        active = false
                        focusManager.clearFocus()
                        onSearchClear()
                    },
                    imageVector = Icons.Filled.Clear,
                    contentDescription = ""
                )
            }
        )
        if (active) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
            ) {
                items(teachers) { teacher ->
                    Row(
                        modifier = Modifier.clickable {
                            onResultClick(teacher.id)
                        }.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
                    ) {
                        AsyncImage(
                            model = teacher.image,
                            contentDescription = "${teacher.fullName} profile image",
                            modifier = Modifier
                                .size(dimensionResource(id = R.dimen.image_small))
                                .padding(dimensionResource(id = R.dimen.padding_small))
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = teacher.fullName,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AuthorSearchBar(
    modifier: Modifier = Modifier,
    searchText: String,
    onSearchChange: (String) -> Unit,
    onSearchClear: () -> Unit,
    onResultClick: (User) -> Unit,
    users: List<User>
) {
    var active by remember {
        mutableStateOf(false)
    }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .wrapContentSize()
            .padding(dimensionResource(id = R.dimen.padding_small))
            .background(color = MaterialTheme.colorScheme.surface)
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = {
                onSearchChange(it)
                active = true },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = stringResource(id = R.string.author)) },
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = "")
            },
            trailingIcon = {
                Icon(
                    modifier = Modifier.clickable {
                        active = false
                        focusManager.clearFocus()
                        onSearchClear()
                    },
                    imageVector = Icons.Filled.Clear,
                    contentDescription = ""
                )
            }
        )
        if (active) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
            ) {
                items(users) { user ->
                    Row(
                        modifier = Modifier.clickable {
                            onResultClick(user)
                            active = false
                        }.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small))
                    ) {
                        AsyncImage(
                            model = user.profileImage,
                            contentDescription = "${user.fullName} profile image",
                            modifier = Modifier
                                .size(dimensionResource(id = R.dimen.image_small))
                                .padding(dimensionResource(id = R.dimen.padding_small))
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Text(
                            text = user.fullName,
                        )
                    }
                }
            }
        }
    }
}




