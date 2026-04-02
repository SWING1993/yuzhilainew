package com.sharker.component

import com.sharker.bean.AlbumData
import com.sharker.bean.Consultant
import com.sharker.bean.Redirect
import com.sharker.bean.interpretBook.HomeInterperBook
import com.sharker.bean.lecture.LectureEntity
import com.sharker.bean.week.WeekLive

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/2 16:17
 */
interface IRecommendPresenter {
    fun getData()
    fun visitRedirect(redirect: Redirect?)
    fun visitAlbumList(college:Int)
    fun visitLiveTopicDetail(columnId:Int?)
    fun visitAlbumDetail(album: AlbumData?)
    fun visitLiveDetail(columnId:Int?)
    fun visitHotspot(id:String?=null)
    fun visitCaseList()
    fun visitCaseDetail(caseId:String?)
    fun visitConsultantList()
    fun visitConsultantDetail(consultant: Consultant)
    fun visitLectureDetail(lecture: LectureEntity?)
    fun visitinterperBookDetail(lecture: HomeInterperBook?)
    fun visitLectureList()
    fun visitInterperBookList()
    fun visitOneWeekDetail(weekLive: WeekLive?)
    fun visitWeekDetail(columnDescUrl:String)
    fun visitWeekRemind()
}