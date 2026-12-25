using System;
using UnityEngine;

namespace LunarisFPS
{
    public enum LunarisMode { TeamDeathmatch, Duel1v1, Wingman2v2, Competitive5v5 }
    public enum LunarisRank
    {
        Novice, Bronze1, Bronze2, Bronze3, Silver1, Silver2, Silver3,
        Gold1, Gold2, Gold3, Platinum1, Platinum2, Platinum3,
        Diamond1, Diamond2, Diamond3, Master, Grandmaster, Legend, EliteChampion
    }

    [Serializable]
    public sealed class ModeRating
    {
        public LunarisMode mode;
        public int rating = 0;
        public int wins;
        public int losses;
    }

    [Serializable]
    internal sealed class MatchProgressData
    {
        public ModeRating[] ratings =
        {
            new ModeRating { mode = LunarisMode.Duel1v1 },
            new ModeRating { mode = LunarisMode.Wingman2v2 },
            new ModeRating { mode = LunarisMode.Competitive5v5 }
        };
    }

    public sealed class MatchProgression : MonoBehaviour
    {
        private const string Key = "lunaris.ranked.v1";
        private MatchProgressData data;

        private void Awake() => Load();

        public ModeRating GetRating(LunarisMode mode)
        {
            if (mode == LunarisMode.TeamDeathmatch) return null;
            foreach (ModeRating rating in data.ratings)
                if (rating.mode == mode) return rating;
            return null;
        }

        public void RecordRankedResult(LunarisMode mode, bool won)
        {
            ModeRating rating = GetRating(mode);
            if (rating == null) return;
            if (won)
            {
                rating.wins++;
                rating.rating = Mathf.Min(5000, rating.rating + 25);
            }
            else
            {
                rating.losses++;
                rating.rating = Mathf.Max(0, rating.rating - 18);
            }
            Save();
        }

        public LunarisRank GetRank(LunarisMode mode)
        {
            ModeRating rating = GetRating(mode);
            int points = rating == null ? 0 : rating.rating;
            if (points >= 3600) return LunarisRank.EliteChampion;
            if (points >= 3300) return LunarisRank.Legend;
            if (points >= 3000) return LunarisRank.Grandmaster;
            if (points >= 2700) return LunarisRank.Master;
            int tier = Mathf.Clamp(points / 150, 0, 17);
            return (LunarisRank)(tier + 1);
        }

        private void Load()
        {
            string json = PlayerPrefs.GetString(Key, "");
            data = string.IsNullOrEmpty(json) ? new MatchProgressData() : JsonUtility.FromJson<MatchProgressData>(json);
            if (data == null || data.ratings == null || data.ratings.Length != 3)
                data = new MatchProgressData();
        }

        private void Save()
        {
            PlayerPrefs.SetString(Key, JsonUtility.ToJson(data));
            PlayerPrefs.Save();
        }
    }

    public sealed class MatchSessionController : MonoBehaviour
    {
        [SerializeField] private LunarisMode mode = LunarisMode.TeamDeathmatch;
        [SerializeField] private int scoreLimit = 30;
        [SerializeField] private LunarisProfile profile;
        [SerializeField] private MatchProgression progression;
        public int TeamKills { get; private set; }
        public int EnemyKills { get; private set; }
        public bool IsFinished { get; private set; }
        public event Action<int, int> ScoreChanged;
        public event Action<bool> MatchFinished;

        private void Awake()
        {
            if (profile == null) profile = FindObjectOfType<LunarisProfile>();
            if (progression == null) progression = FindObjectOfType<MatchProgression>();
        }

        public void RegisterPlayerKill()
        {
            if (IsFinished) return;
            TeamKills++;
            profile?.RecordKill();
            ScoreChanged?.Invoke(TeamKills, EnemyKills);
            CheckFinish();
        }

        public void RegisterEnemyKill()
        {
            if (IsFinished) return;
            EnemyKills++;
            ScoreChanged?.Invoke(TeamKills, EnemyKills);
            CheckFinish();
        }

        private void CheckFinish()
        {
            if (mode != LunarisMode.TeamDeathmatch || TeamKills < scoreLimit && EnemyKills < scoreLimit) return;
            bool won = TeamKills > EnemyKills;
            Finish(won);
        }

        public void Finish(bool won)
        {
            if (IsFinished) return;
            IsFinished = true;
            profile?.RecordMatch(won);
            if (mode != LunarisMode.TeamDeathmatch) progression?.RecordRankedResult(mode, won);
            MatchFinished?.Invoke(won);
        }
    }
}