package com.example.mobile_dev_project.data.remote
import com.example.mobile_dev_project.data.model.Forecast
import com.example.mobile_dev_project.data.model.Status
import com.example.mobile_dev_project.data.model.Task
import com.example.mobile_dev_project.data.model.TimeStampedWeather
import com.example.mobile_dev_project.data.model.Weather
import kotlinx.serialization.Serializable

@Serializable data class MainDto(
    val temp: Double?,
    val humidity: Double?,
)
@Serializable data class ConditionDto(
    val description: String? = null,
    val icon: String? = null
)
@Serializable data class CurrentDto(val main: MainDto,
                                    val weather: List<ConditionDto> = emptyList(),
    )

fun CurrentDto.toEntity(): Weather {
    val desc = weather.firstOrNull { it.description != null }?.description
    val humidity = main.humidity
    val icon = weather.firstOrNull { it.icon != null }?.icon
    var iconUrl : String? = null
    if (icon != null)
    {
        iconUrl = "https://openweathermap.org/payload/api/media/file/" +
                icon +
                ".png"
    }
    return Weather(
        temp=main.temp,
        humidity=humidity,
        description=desc,
        iconUrl=iconUrl,
    )
}

@Serializable data class ForecastEntryDto(val dt: Long,
                                          val main: MainDto,
                                          val weather: List<ConditionDto> = emptyList())
@Serializable data class CityDto(val timezone: Int)
@Serializable data class ForecastDto(
    val list: List<ForecastEntryDto>, val city: CityDto)

fun ForecastDto.toEntity(): Forecast {
    val weathers = list.map {
        TimeStampedWeather(
            it.dt,
            CurrentDto(it.main, it.weather).toEntity()
        )
    }

    return Forecast(
        weathers,
                city.timezone
    )
}