package com.example.data.local

import com.example.data.model.HealthMilestone

object HealthMilestoneCatalog {
    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    val milestones: List<HealthMilestone> = listOf(
        HealthMilestone(
            id = "20m",
            durationMillis = 20 * MINUTE,
            badgeEn = "20 min",
            badgeBn = "২০ মিনিট",
            titleEn = "Pulse & blood pressure settle",
            titleBn = "হৃদস্পন্দন ও রক্তচাপ স্বাভাবিক",
            summaryEn = "Heart rate begins returning toward its resting baseline.",
            summaryBn = "হৃদস্পন্দন স্বাভাবিক ছন্দে ফিরে আসতে শুরু করে।",
            detailEn = "Nicotine acts as a stimulant that squeezes blood vessels and raises heart rate. Within 20 minutes of your last cigarette, peripheral circulation warms slightly and blood pressure starts easing downward.",
            detailBn = "নিকোটিন রক্তনালী সংকুচিত করে ও হৃদস্পন্দন বাড়ায়। শেষ সিগারেটের মাত্র ২০ মিনিটের মধ্যে রক্তচাপ নামতে শুরু করে এবং হাত-পায়ে রক্ত চলাচল স্বাভাবিক হতে থাকে।"
        ),
        HealthMilestone(
            id = "8h",
            durationMillis = 8 * HOUR,
            badgeEn = "8 hours",
            badgeBn = "৮ ঘণ্টা",
            titleEn = "Oxygen levels rebound",
            titleBn = "রক্তে অক্সিজেনের মাত্রা বাড়ে",
            summaryEn = "Carbon monoxide falls sharply; oxygen binds normally again.",
            summaryBn = "কার্বন মনোক্সাইড কমে গিয়ে রক্তে অক্সিজেন বৃদ্ধি পায়।",
            detailEn = "Smoke carries carbon monoxide, which crowds oxygen off red blood cells. After 8 hours, carbon monoxide levels drop nearly halfway back to baseline, letting your heart and brain breathe cleaner.",
            detailBn = "সিগারেটের ধোঁয়ার কার্বন মনোক্সাইড অক্সিজেনের জায়গা দখল করে নেয়। ৮ ঘণ্টা পর এর মাত্রা প্রায় অর্ধেক কমে যায়, ফলে মস্তিষ্ক ও হৃদযন্ত্র বেশি অক্সিজেন পায়।"
        ),
        HealthMilestone(
            id = "24h",
            durationMillis = 24 * HOUR,
            badgeEn = "24 hours",
            badgeBn = "২৪ ঘণ্টা",
            titleEn = "Cardiac strain eases",
            titleBn = "হৃদযন্ত্রের চাপ কমে",
            summaryEn = "Heart attack risk begins to decline slightly.",
            summaryBn = "হৃদরোগ ও হার্ট অ্যাটাকের ঝুঁকি কমতে শুরু করে।",
            detailEn = "With a full day free of smoke, oxygen transport improves and sudden vascular spasms become less likely. One full day is a huge physiological turning point.",
            detailBn = "পুরো একটি দিন ধূমপানমুক্ত থাকলে রক্তে অক্সিজেন সরবরাহ উন্নত হয় এবং রক্তনালীর হঠাৎ সংকোচনের ঝুঁকি কমে যায়।"
        ),
        HealthMilestone(
            id = "48h",
            durationMillis = 48 * HOUR,
            badgeEn = "48 hours",
            badgeBn = "৪৮ ঘণ্টা",
            titleEn = "Taste & smell awaken",
            titleBn = "স্বাদ ও ঘ্রাণশক্তি ফিরতে থাকে",
            summaryEn = "Damaged nerve endings start regrowing noticeably.",
            summaryBn = "ক্ষতিগ্রস্ত স্নায়ুগুলো নতুন করে সক্রিয় হতে শুরু করে।",
            detailEn = "Chemical irritants dull receptors on your tongue and inside your nose. At 48 hours, nerve regrowth accelerates—food flavors, tea aroma, and fresh air grow sharper.",
            detailBn = "ধোঁয়ার রাসায়নিক পদার্থ স্বাদ ও ঘ্রাণের স্নায়ু ভোঁতা করে দেয়। ৪৮ ঘণ্টা পর এগুলো দ্রুত সেরে উঠতে থাকে, ফলে খাবারের আসল স্বাদ ফিরতে শুরু করে।"
        ),
        HealthMilestone(
            id = "72h",
            durationMillis = 72 * HOUR,
            badgeEn = "72 hours",
            badgeBn = "৭২ ঘণ্টা",
            titleEn = "Breathing feels lighter",
            titleBn = "শ্বাস নেওয়া সহজ হয়",
            summaryEn = "Bronchial tubes relax and energy capacity improves.",
            summaryBn = "শ্বাসনালী শিথিল হয় এবং ফুসফুসের কর্মক্ষমতা বাড়ে।",
            detailEn = "By 72 hours, active nicotine clears from the bloodstream. The airways inside your lungs relax and widen, allowing deeper breaths and steadier oxygen exchange.",
            detailBn = "৭২ ঘণ্টার মধ্যে শরীর থেকে নিকোটিন বেরিয়ে যায়। ফুসফুসের শ্বাসনালী প্রসারিত হয়, ফলে শ্বাস-প্রশ্বাস আগের চেয়ে অনেক হালকা লাগে।"
        ),
        HealthMilestone(
            id = "2w",
            durationMillis = 14 * DAY,
            badgeEn = "2 weeks",
            badgeBn = "২ সপ্তাহ",
            titleEn = "Circulation & lungs climb",
            titleBn = "রক্ত চলাচল ও ফুসফুসের উন্নতি",
            summaryEn = "Walking, stairs, and everyday stamina feel noticeably easier.",
            summaryBn = "হাঁটা ও সিঁড়ি ভাঙা আগের চেয়ে অনেক সহজ মনে হয়।",
            detailEn = "Vascular flexibility recovers and blood flow improves to extremities. Early lung function gains make brisk walks and exercise far less taxing.",
            detailBn = "রক্তনালীর স্থিতিস্থাপকতা ফিরে আসে এবং হাত-পায়ে রক্ত সঞ্চালন বাড়ে। দৈনন্দিন চলাফেরা ও ব্যায়ামে হাঁপিয়ে ওঠা কমতে থাকে।"
        ),
        HealthMilestone(
            id = "1m",
            durationMillis = 30 * DAY,
            badgeEn = "1 month",
            badgeBn = "১ মাস",
            titleEn = "Cilia sweep the lungs clean",
            titleBn = "ফুসফুস পরিষ্কার হওয়া শুরু",
            summaryEn = "Coughing and shortness of breath steadily decrease.",
            summaryBn = "কাশি ও শ্বাসকষ্ট ধীরে ধীরে কমে আসে।",
            detailEn = "Microscopic hair-like cilia inside your lungs regenerate and push trapped mucus and tar outward, lowering infection risk and clearing morning congestion.",
            detailBn = "ফুসফুসের ভেতরের সূক্ষ্ম সিলিয়াগুলো পুনরায় সক্রিয় হয়ে জমে থাকা কফ ও টার পরিষ্কার করে এবং সংক্রমণের ঝুঁকি কমায়।"
        ),
        HealthMilestone(
            id = "3m",
            durationMillis = 90 * DAY,
            badgeEn = "3 months",
            badgeBn = "৩ মাস",
            titleEn = "Stamina & lung efficiency surge",
            titleBn = "সহনশক্তি ও ফুসফুসের দক্ষতা বৃদ্ধি",
            summaryEn = "Significant boost in endurance and oxygen efficiency.",
            summaryBn = "শ্বাসক্ষমতা ও শারীরিক শক্তির উল্লেখযোগ্য উন্নতি।",
            detailEn = "Over three smoke-free months, lung function can improve substantially and everyday circulation supports deeper sleep, sharper focus, and athletic stamina.",
            detailBn = "তিন মাস ধূমপানমুক্ত থাকলে ফুসফুসের কার্যক্ষমতা অনেক বৃদ্ধি পায়, ঘুম গভীর হয় এবং কাজে মনোযোগ বাড়ে।"
        ),
        HealthMilestone(
            id = "1y",
            durationMillis = 365 * DAY,
            badgeEn = "1 year",
            badgeBn = "১ বছর",
            titleEn = "Heart risk cut in half",
            titleBn = "হৃদরোগের ঝুঁকি প্রায় অর্ধেক",
            summaryEn = "Excess risk of coronary heart disease drops roughly by 50%.",
            summaryBn = "করোনারি হৃদরোগের অতিরিক্ত ঝুঁকি প্রায় ৫০% কমে যায়।",
            detailEn = "After one full year without smoking, arterial inflammation drops dramatically and your added risk of coronary heart disease is roughly half that of a continuing smoker.",
            detailBn = "এক বছর পূর্ণ হলে ধমনীর প্রদাহ অনেক কমে যায় এবং ধূমপায়ী ব্যক্তির তুলনায় হৃদরোগের অতিরিক্ত ঝুঁকি প্রায় অর্ধেকে নেমে আসে।"
        )
    )
}
