package com.example.ea.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ea.database.AppDatabase
import com.example.ea.model.Doctor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DoctorViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)

    private val _doctors = MutableStateFlow<List<Doctor>>(emptyList())
    val doctors: StateFlow<List<Doctor>> = _doctors

    init {
        viewModelScope.launch {
            if (db.doctorDao().getCount() == 0) {
                db.doctorDao().insertAll(generateInitialDoctors())
            }
            _doctors.value = db.doctorDao().getAllDoctors()
        }
    }

    private fun generateInitialDoctors(): List<Doctor> {
        val names = listOf(
            "张爱宠" to "女", "李明达" to "男", "王小萌" to "女",
            "陈思远" to "男", "赵心怡" to "女", "刘宇轩" to "男",
            "林晓雪" to "女", "黄志豪" to "男", "周静怡" to "女", "吴伟杰" to "男"
        )
        val specialties = listOf(
            "犬猫内科", "宠物外科", "宠物皮肤科", "宠物眼科",
            "宠物牙科", "异宠诊疗", "宠物骨科", "宠物心脏科",
            "宠物中医", "宠物营养学"
        )
        val hospitals = listOf(
            "爱心宠物医院", "萌宠佳医", "宠爱有家动物诊所",
            "小脚丫宠物医院", "阳光宠物诊疗中心"
        )
        val workTimes = listOf(
            "周一至周五 9:00-18:00", "周一至周六 8:30-17:30",
            "全周 10:00-20:00", "周二至周日 9:00-19:00"
        )

        return names.mapIndexed { index, (name, gender) ->
            Doctor(
                name = name,
                gender = gender,
                avatarResIndex = index,
                phone = "1${(30..99).random()}${(1000..9999).random()}${(1000..9999).random()}",
                hospital = hospitals[index % hospitals.size],
                specialty = specialties[index],
                workTime = workTimes[index % workTimes.size],
                recentPatients = (15..120).random(),
                experience = (2..20).random(),
                rating = (35..50).random() / 10f,
                introduction = "从事${specialties[index]}工作${(2..20).random()}年，" +
                        "擅长${specialties[index]}相关疾病的诊疗，" +
                        "对待每一位毛孩子都充满爱心与耐心。"
            )
        }
    }
}
