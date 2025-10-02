package com.cosanodev.pokeapp.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import coil.network.HttpException
import com.cosanodev.pokeapp.data.DataConstants.POKE_API_LOADED_ITEMS
import com.cosanodev.pokeapp.data.datasource.PokeApiService
import com.cosanodev.pokeapp.data.response.toEntity
import com.cosanodev.pokeapp.domain.entity.PokemonEntity
import okio.IOException
import javax.inject.Inject

class PokemonPagingSource @Inject constructor(private val pokeApi: PokeApiService): PagingSource<Int, PokemonEntity>() {
    override fun getRefreshKey(state: PagingState<Int, PokemonEntity>): Int? {
        return state.anchorPosition
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, PokemonEntity> {
        return try {
            val offset = params.key ?: 0
            val response = pokeApi.fetchPokemonList(offset)

            val body = response.body()
            if (!response.isSuccessful || body == null) {
                return LoadResult.Error(retrofit2.HttpException(response))
            }

            val pokemonList = body.results.mapNotNull { it.toEntity() }

            val prevKey = if (offset > 0) offset - POKE_API_LOADED_ITEMS else null
            val nextKey = if (body.next != null) offset + POKE_API_LOADED_ITEMS else null

            LoadResult.Page(
                data = pokemonList,
                prevKey = prevKey,
                nextKey = nextKey
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

}